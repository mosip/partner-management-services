/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import io.mosip.kernel.core.dataaccess.spi.repository.BaseRepository;
import io.mosip.pms.common.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationsSummaryRepository extends BaseRepository<NotificationEntity, String> {

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (n.notification_type IN (:notificationTypeList)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (n.notification_type IN (:notificationTypeList)) " +
                    "AND (n.partner_id IN (:partnerIdList)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllNotifications(
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationTypeList") List<String> notificationTypeList,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:certificateId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'certificateId') ILIKE CONCAT('%', :certificateId, '%')) " +
            "AND (:issuedBy IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'issuedBy') ILIKE CONCAT('%', :issuedBy, '%')) " +
            "AND (:issuedTo IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'issuedTo') ILIKE CONCAT('%', :issuedTo, '%')) " +
            "AND (:partnerDomain IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'partnerDomain') = LOWER(:partnerDomain)) " +
            "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:certificateId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'certificateId') ILIKE CONCAT('%', :certificateId, '%')) " +
                    "AND (:issuedBy IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'issuedBy') ILIKE CONCAT('%', :issuedBy, '%')) " +
                    "AND (:issuedTo IS NULL OR (CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'issuedTo') ILIKE CONCAT('%', :issuedTo, '%')) " +
                    "AND (:partnerDomain IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'partnerDomain') = LOWER(:partnerDomain)) " +
                    "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'certificateDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) ",
                    nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllRootIntermediatePartnerCertNotifications(
            @Param("certificateId") String certificateId,
            @Param("issuedBy") String issuedBy,
            @Param("issuedTo") String issuedTo,
            @Param("partnerDomain") String partnerDomain,
            @Param("expiryDate") String expiryDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:createdFromDate IS NULL OR CAST(CAST(n.cr_dtimes AS TIMESTAMP) AS DATE) >= CAST(:createdFromDate AS DATE)) " +
            "AND (:createdToDate IS NULL OR CAST(CAST(n.cr_dtimes AS TIMESTAMP) AS DATE) <= CAST(:createdToDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:createdFromDate IS NULL OR CAST(CAST(n.cr_dtimes AS TIMESTAMP) AS DATE) >= CAST(:createdFromDate AS DATE)) " +
                    "AND (:createdToDate IS NULL OR CAST(CAST(n.cr_dtimes AS TIMESTAMP) AS DATE) <= CAST(:createdToDate AS DATE)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfWeeklyNotifications(
            @Param("createdFromDate") String createdFromDate,
            @Param("createdToDate") String createdToDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:ftmId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'ftmId') ILIKE CONCAT('%', :ftmId, '%')) " +
            "AND (:make IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'make') ILIKE CONCAT('%', :make, '%')) " +
            "AND (:model IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'model') ILIKE CONCAT('%', :model, '%')) " +
            "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:ftmId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'ftmId') ILIKE CONCAT('%', :ftmId, '%')) " +
                    "AND (:make IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'make') ILIKE CONCAT('%', :make, '%')) " +
                    "AND (:model IS NULL OR (CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'model') ILIKE CONCAT('%', :model, '%')) " +
                    "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'ftmDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllFtmChipCertNotifications(
            @Param("ftmId") String ftmId,
            @Param("make") String make,
            @Param("model") String model,
            @Param("expiryDate") String expiryDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:apiKeyName IS NULL OR (CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'apiKeyName') ILIKE CONCAT('%', :apiKeyName, '%')) " +
            "AND (:policyName IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'policyName') = LOWER(:policyName)) " +
            "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:apiKeyName IS NULL OR (CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'apiKeyName') ILIKE CONCAT('%', :apiKeyName, '%')) " +
                    "AND (:policyName IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'policyName') = LOWER(:policyName)) " +
                    "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'apiKeyDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllApiKeyNotifications(
            @Param("apiKeyName") String apiKeyName,
            @Param("policyName") String policyName,
            @Param("expiryDate") String expiryDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:sbiId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'sbiId') ILIKE CONCAT('%', :sbiId, '%')) " +
            "AND (:sbiVersion IS NULL OR (CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'sbiVersion') ILIKE CONCAT('%', :sbiVersion, '%')) " +
            "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:sbiId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'sbiId') ILIKE CONCAT('%', :sbiId, '%')) " +
                    "AND (:sbiVersion IS NULL OR (CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'sbiVersion') ILIKE CONCAT('%', :sbiVersion, '%')) " +
                    "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'sbiDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllSbiNotifications(
            @Param("sbiId") String sbiId,
            @Param("sbiVersion") String sbiVersion,
            @Param("expiryDate") String expiryDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);

    @Query(value = "SELECT * " +
            "FROM notifications n " +
            "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
            "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
            "AND (n.partner_id IN (:partnerIdList)) " +
            "AND (:mispLicenseKeyName IS NULL OR (CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'mispLicenseKeyName') ILIKE CONCAT('%', :mispLicenseKeyName, '%')) " +
            "AND (:mispPartnerId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'mispPartnerId') ILIKE CONCAT('%', :mispPartnerId, '%')) " +
            "AND (:policyName IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'policyName') ILIKE CONCAT('%', :policyName, '%')) " +
            "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) " +
            "ORDER BY n.cr_dtimes DESC",

            countQuery = "SELECT COUNT(*) " +
                    "FROM notifications n " +
                    "WHERE (:notificationStatus IS NULL OR LOWER(n.notification_status) = LOWER(:notificationStatus)) " +
                    "AND (:notificationType IS NULL OR LOWER(n.notification_type) = LOWER(:notificationType)) " +
                    "AND (n.partner_id IN (:partnerIdList)) " +
                    "AND (:mispLicenseKeyName IS NULL OR (CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'mispLicenseKeyName') ILIKE CONCAT('%', :mispLicenseKeyName, '%')) " +
                    "AND (:mispPartnerId IS NULL OR (CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'mispPartnerId') ILIKE CONCAT('%', :mispPartnerId, '%')) " +
                    "AND (:policyName IS NULL OR LOWER(CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'policyName') ILIKE CONCAT('%', :policyName, '%')) " +
                    "AND (:expiryDate IS NULL OR CAST(CAST(CAST(n.notification_details_json AS JSONB)->'mispLicenseKeyDetails'->0->>'expiryDateTime' AS TIMESTAMP) AS DATE) = CAST(:expiryDate AS DATE)) ",
            nativeQuery = true)
    Page<NotificationEntity> getSummaryOfAllMispLicenseKeyNotifications(
            @Param("mispLicenseKeyName") String mispLicenseKeyName,
            @Param("mispPartnerId") String mispPartnerId,
            @Param("policyName") String policyName,
            @Param("expiryDate") String expiryDate,
            @Param("notificationStatus") String notificationStatus,
            @Param("notificationType") String notificationType,
            @Param("partnerIdList") List<String> partnerIdList,
            Pageable pageable);
}
