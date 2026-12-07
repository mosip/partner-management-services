/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import io.mosip.kernel.core.dataaccess.spi.repository.BaseRepository;
import io.mosip.pms.common.entity.ApiKeyRequestsSummaryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository("ApiKeyRequestSummaryRepository")
public interface ApiKeyRequestSummaryRepository extends BaseRepository<ApiKeyRequestsSummaryEntity, String> {

    @Query(value = "SELECT new io.mosip.pms.common.entity.ApiKeyRequestsSummaryEntity(" +
            "pp.apiKeyId, pp.partnerId, pp.label, p.name, pp.policyId, ap.name, ap.descr, pg.id, pg.name, pg.desc, " +
            "p.partnerTypeCode, " +
            "CASE " +
            "WHEN pp.isActive = false THEN 'deactivated' " +
            "WHEN pp.isActive = true THEN 'activated' " +
            "END, " +
            "pp.createdDateTime, pp.validToDatetime, " +
            "CASE " +
            "WHEN pp.validToDatetime < CURRENT_DATE THEN true " +
            "ELSE false " +
            "END AS isApiKeyExpiredStatus ) " +
            "FROM PartnerPolicyV2 pp " +
            "LEFT JOIN pp.partner p " +
            "LEFT JOIN pp.policy ap " +
            "LEFT JOIN ap.policyGroup pg " +
            "WHERE (:partnerId IS NULL OR lower(pp.partnerId) LIKE %:partnerId%) " +
            "AND (:partnerType IS NULL OR lower(p.partnerTypeCode) = :partnerType) " +
            "AND (:apiKeyLabel IS NULL OR lower(pp.label) LIKE %:apiKeyLabel%) " +
            "AND (:orgName IS NULL OR lower(p.name) LIKE %:orgName%) " +
            "AND (:policyName IS NULL OR lower(ap.name) LIKE %:policyName%) " +
            "AND (:policyGroupName IS NULL OR lower(pg.name) LIKE %:policyGroupName%) " +
            "AND (:status IS NULL OR " +
            "(:status = 'deactivated' AND pp.isActive = false) " +
            "OR (:status = 'activated' AND pp.isActive = true)) " +
            "AND (:isPartnerAdmin = true OR (p.id IN :partnerIdList)) " +
            "AND ((:expiryPeriod IS NULL) OR (pp.validToDatetime BETWEEN :expiryStartDate AND :expiryEndDate)) "
    )
    Page<ApiKeyRequestsSummaryEntity> getSummaryOfAllApiKeyRequests(
            @Param("partnerId") String partnerId,
            @Param("partnerType") String partnerType,
            @Param("apiKeyLabel") String apiKeyLabel,
            @Param("orgName") String orgName,
            @Param("policyName") String policyName,
            @Param("policyGroupName") String policyGroupName,
            @Param("status") String status,
            @Param("partnerIdList") List<String> partnerIdList,
            @Param("isPartnerAdmin") boolean isPartnerAdmin,
            @Param("expiryStartDate") LocalDateTime expiryStartDate,
            @Param("expiryEndDate") LocalDateTime expiryEndDate,
            @Param("expiryPeriod") Integer expiryPeriod,
            Pageable pageable
    );

}
