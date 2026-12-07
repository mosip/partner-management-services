/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.tasklets;

import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.pms.common.constant.AuditConstant;
import io.mosip.pms.common.constant.PartnerConstants;
import io.mosip.pms.common.util.PMSLogger;
import io.mosip.pms.device.authdevice.entity.DeviceDetail;
import io.mosip.pms.device.authdevice.entity.SecureBiometricInterface;
import io.mosip.pms.device.authdevice.entity.SecureBiometricInterfaceHistory;
import io.mosip.pms.device.authdevice.repository.DeviceDetailRepository;
import io.mosip.pms.device.authdevice.repository.SecureBiometricInterfaceHistoryRepository;
import io.mosip.pms.device.authdevice.repository.SecureBiometricInterfaceRepository;
import io.mosip.pms.device.authdevice.service.impl.SecureBiometricInterfaceServiceImpl;
import io.mosip.pms.device.util.AuditUtil;
import io.mosip.pms.partner.constant.PartnerServiceAuditEnum;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

@Component
public class SbiExpiryAutoDeactivationTasklet implements Tasklet {

    private Logger log = PMSLogger.getLogger(SbiExpiryAutoDeactivationTasklet.class);

    @Autowired
    SecureBiometricInterfaceRepository sbiRepository;

    @Autowired
    DeviceDetailRepository deviceDetailRepository;

    @Autowired
    SecureBiometricInterfaceHistoryRepository sbiHistoryRepository;

    @Autowired
    SecureBiometricInterfaceServiceImpl secureBiometricInterfaceServiceImpl;

    @Autowired
    AuditUtil auditUtil;

    @Value("${mosip.pms.batch.job.skips.partner.ids:}")
    private String skipPartnerIdsConfig;

    private Set<String> skipPartnerIds = Collections.emptySet();

    @PostConstruct
    public void initSkipPartnerIds() {
        if (skipPartnerIdsConfig != null && !skipPartnerIdsConfig.trim().isEmpty()) {
            skipPartnerIds = Arrays.stream(skipPartnerIdsConfig.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("SbiExpiryAutoDeactivationTasklet: START");
        int countOfSbiDeactivated = 0;
        int countOfSbiRejected = 0;
        try {
            log.info("As per configuration, skip the SBIs which created by partner ids: {}", skipPartnerIds);
            // Step 1: get all the SBI's which are approved and pending_approval
            List<SecureBiometricInterface> sbiList = sbiRepository.findAllApprovedAndPendingSBI();
            int sbiCount = sbiList.size();
            log.info("Found {} SBIs which are approved and pending_approval.", sbiCount);
            for (SecureBiometricInterface sbiDetail : sbiList) {
                // Step 2: For each SBI check if it is expired or not
                try {
                    if (!skipPartnerIds.contains(sbiDetail.getProviderId())) {
                        String sbiId = sbiDetail.getId();
                        String sbiStatus = sbiDetail.getApprovalStatus();
                        if (sbiDetail.getSwExpiryDateTime() != null) {
                            LocalDateTime sbiExpiryDateTime = sbiDetail.getSwExpiryDateTime();
                            if (sbiExpiryDateTime.isBefore(LocalDateTime.now())) {
                                if (sbiStatus.equals(PartnerConstants.APPROVED) && sbiDetail.isActive()) {
                                    // Step 3: Deactivate approved devices
                                    List<DeviceDetail> approvedDevices = deviceDetailRepository.findApprovedDevicesBySbiId(sbiId);
                                    if (!approvedDevices.isEmpty()) {
                                        for (DeviceDetail deviceDetail : approvedDevices) {
                                            deviceDetail.setIsActive(false);
                                            deviceDetail.setUpdDtimes(LocalDateTime.now(ZoneId.of("UTC")));
                                            deviceDetail.setUpdBy(this.getClass().getSimpleName());
                                            deviceDetailRepository.save(deviceDetail);
                                            auditUtil.setAuditRequestDto(PartnerServiceAuditEnum.DEACTIVATE_DEVICE_WITH_EXPIRED_SBI_SUCCESS, deviceDetail.getId(), "deviceDetailId", AuditConstant.AUDIT_SYSTEM);
                                        }
                                        log.info("{} approved devices have been deactivated for SBI id: {}", approvedDevices.size(), sbiId);
                                    }
                                    // Step 4: Reject pending_approval devices
                                    List<DeviceDetail> pendingApprovalDevices = deviceDetailRepository.findPendingApprovalDevicesBySbiId(sbiId);
                                    if (!pendingApprovalDevices.isEmpty()) {
                                        for (DeviceDetail deviceDetail : pendingApprovalDevices) {
                                            deviceDetail.setApprovalStatus(PartnerConstants.REJECTED);
                                            deviceDetail.setUpdDtimes(LocalDateTime.now(ZoneId.of("UTC")));
                                            deviceDetail.setUpdBy(this.getClass().getSimpleName());
                                            deviceDetailRepository.save(deviceDetail);
                                            auditUtil.setAuditRequestDto(PartnerServiceAuditEnum.REJECT_DEVICE_WITH_EXPIRED_SBI_SUCCESS, deviceDetail.getId(), "deviceDetailId", AuditConstant.AUDIT_SYSTEM);
                                        }
                                        log.info("{} pending approval devices have been rejected for SBI id: {}", pendingApprovalDevices.size(), sbiId);
                                    }
                                    // Step 5: deactivate SBI if it is approved
                                    sbiDetail.setActive(false);
                                    countOfSbiDeactivated++;
                                    log.info("SBI with id {} has been deactivated for Partner id: {}", sbiId, sbiDetail.getProviderId());
                                } else {
                                    // Step 6: reject SBI if it is pending_approval
                                    sbiDetail.setApprovalStatus(PartnerConstants.REJECTED);
                                    countOfSbiRejected++;
                                    log.info("SBI with id {} has been rejected for Partner id : {}", sbiId, sbiDetail.getProviderId());
                                }
                                sbiDetail.setUpdDtimes(LocalDateTime.now(ZoneId.of("UTC")));
                                sbiDetail.setUpdBy(this.getClass().getSimpleName());
                                SecureBiometricInterface updatedSbi = sbiRepository.save(sbiDetail);
                                SecureBiometricInterfaceHistory history = new SecureBiometricInterfaceHistory();
                                secureBiometricInterfaceServiceImpl.getUpdateHistoryMapping(history, updatedSbi);
                                sbiHistoryRepository.save(history);
                                auditUtil.setAuditRequestDto(PartnerServiceAuditEnum.DEACTIVATE_EXPIRED_SBI_SUCCESS, sbiId, "sbiId", AuditConstant.AUDIT_SYSTEM);
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Error deactivating the SBI with id {} for partner id {}: {} }", sbiDetail.getId(), sbiDetail.getProviderId(), e.getMessage(), e);
                    auditUtil.setAuditRequestDto(PartnerServiceAuditEnum.DEACTIVATE_EXPIRED_SBI_FAILURE, sbiDetail.getId(), "sbiId", AuditConstant.AUDIT_SYSTEM);
                }
            }
        } catch (Exception e) {
            log.error("Error occurred while running SbiAutoDeactivationTasklet: {}", e.getMessage());
        }
        log.info("SbiExpiryAutoDeactivationTasklet: DONE — " + countOfSbiDeactivated + " SBIs deactivated, "
                + countOfSbiRejected + " SBIs rejected.");
        return RepeatStatus.FINISHED;
    }
}
