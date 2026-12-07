/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.tasklets;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

import io.mosip.pms.common.dto.Type;
import io.mosip.pms.common.helper.WebSubPublisher;
import io.mosip.pms.device.util.AuditUtil;
import io.mosip.pms.partner.constant.PartnerServiceAuditEnum;
import io.mosip.pms.partner.manager.constant.AuditConstant;
import io.mosip.pms.partner.manager.service.impl.PartnerManagementServiceImpl;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.pms.common.constant.PartnerConstants;
import io.mosip.pms.common.entity.PartnerPolicy;
import io.mosip.pms.common.repository.PartnerPolicyRepository;
import io.mosip.pms.common.util.PMSLogger;
import io.mosip.pms.common.constant.EventType;
import io.mosip.pms.common.util.MapperUtils;

/**
 * Batch Job to auto deactivate API Keys after expiry.
 */
@Component
public class ApiKeyExpiryAutoDeactivationTasklet implements Tasklet {

    private Logger log = PMSLogger.getLogger(ApiKeyExpiryAutoDeactivationTasklet.class);

    @Autowired
    PartnerPolicyRepository partnerPolicyRepository;

    @Autowired
    private AuditUtil auditUtil;

    @Autowired
    WebSubPublisher webSubPublisher;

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
        log.info("ApiKeyExpiryAutoDeactivationTasklet: START");
        int deactivatedCount = 0;
        try {
            // Fetch all active API keys
            log.info("As per configuration, skip the API keys which created by partner ids: {}", skipPartnerIds);
            List<PartnerPolicy> apiKeyList = partnerPolicyRepository.findAllActiveApiKeys();
            for (PartnerPolicy apiKeyDetails : apiKeyList) {
                String partnerId = apiKeyDetails.getPartner().getId();
                String apiKeyLabel = apiKeyDetails.getLabel();
                try {
                    if(!skipPartnerIds.contains(apiKeyDetails.getPartner().getId())) {
                        if (apiKeyDetails.getValidToDatetime() != null &&
                                apiKeyDetails.getValidToDatetime().toLocalDateTime().isBefore(LocalDateTime.now())) {

                            // Deactivate API Key
                            apiKeyDetails.setIsActive(false);
                            apiKeyDetails.setUpdDtimes(Timestamp.valueOf(LocalDateTime.now()));
                            apiKeyDetails.setUpdBy(this.getClass().getSimpleName());
                            partnerPolicyRepository.save(apiKeyDetails);

                            // Send event to websub publisher
                            Map<String, Object> data = new HashMap<>();
                            data.put(PartnerConstants.APIKEY_DATA, MapperUtils.mapKeyDataToPublishDto(apiKeyDetails));
                            Type type = new Type();
                            type.setName(PartnerManagementServiceImpl.class.getSimpleName());
                            type.setNamespace(PartnerManagementServiceImpl.class.getName());
                            webSubPublisher.notify(EventType.APIKEY_UPDATED, data, type);

                            // Audit log
                            auditUtil.setAuditRequestDto(
                                    PartnerServiceAuditEnum.DEACTIVATE_EXPIRED_API_KEY_SUCCESS,
                                    partnerId,
                                    "partnerId",
                                    AuditConstant.AUDIT_SYSTEM
                            );

                            // TODO: Send email notification to partner

                            deactivatedCount++;
                            log.info("Deactivated expired API Key '{}' for partner id : {}", apiKeyLabel, partnerId);
                        }
                    }
                } catch (Exception e) {
                    log.error("Error deactivating API Key '{}' for partner id {}: {}", apiKeyLabel, partnerId, e.getMessage(), e);
                    auditUtil.setAuditRequestDto(
                            PartnerServiceAuditEnum.DEACTIVATE_EXPIRED_API_KEY_FAILURE,
                            partnerId,
                            "partnerId",
                            AuditConstant.AUDIT_SYSTEM
                    );
                }
            }
        } catch (Exception e) {
            log.error("Error occurred while running ApiKeyExpiryAutoDeactivationTasklet: {}", e.getMessage(), e);
        }
        log.info("ApiKeyExpiryAutoDeactivationTasklet: DONE, deactivated {} expired API Keys.", deactivatedCount);
        return RepeatStatus.FINISHED;
    }
}
