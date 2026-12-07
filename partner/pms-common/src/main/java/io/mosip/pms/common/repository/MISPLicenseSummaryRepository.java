/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import io.mosip.kernel.core.dataaccess.spi.repository.BaseRepository;
import io.mosip.pms.common.entity.MISPLicenseSummaryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository("MISPLicenseSummaryRepository")
public interface MISPLicenseSummaryRepository extends BaseRepository<MISPLicenseSummaryEntity, String> {

    @Query(value = "SELECT new MISPLicenseSummaryEntity(" +
            "m.mispLicenseId, m.mispId, p.name, pg.id, pg.name, pg.desc, ap.id, ap.name, " +
            "ap.descr, m.licenseKeyName, " +
            "CONCAT(FUNCTION('repeat', '*', LENGTH(m.licenseKey) - 4), SUBSTRING(m.licenseKey, LENGTH(m.licenseKey) - 3, 4)) as maskedLicenseKey, " +
            "CASE " +
            "WHEN (m.isActive = true) THEN 'ACTIVE' " +
            "WHEN (m.isActive = false) THEN 'INACTIVE' " +
            "END as status, " +
            "m.createdDateTime, m.validToDate) " +
            "FROM MISPLicenseEntityV2 m " +
            "LEFT JOIN m.policy ap " +
            "LEFT JOIN m.partner p " +
            "LEFT JOIN p.policyGroup pg " +
            "WHERE (:partnerId IS NULL OR lower(m.mispId) LIKE %:partnerId%) " +
            "AND (:orgName IS NULL OR lower(p.name) LIKE %:orgName%) " +
            "AND (:policyGroupName IS NULL OR lower(pg.name) LIKE %:policyGroupName%) " +
            "AND (:policyName IS NULL OR lower(ap.name) LIKE %:policyName%) " +
            "AND (:licenseKeyName IS NULL OR lower(m.licenseKeyName) LIKE %:licenseKeyName%) " +
            "AND (:status IS NULL OR " +
            "(" +
            "  (:status = 'ACTIVE' AND m.isActive = true) " +
            "  OR (:status = 'INACTIVE' AND m.isActive = false) " +
            ")) " +
            "AND ((:expiryPeriod IS NULL) OR (m.validToDate BETWEEN :expiryStartDate AND :expiryEndDate)) "
    )
    Page<MISPLicenseSummaryEntity> getSummaryOfAllMispLicenseDetails(
            @Param("partnerId") String partnerId,
            @Param("orgName") String orgName,
            @Param("policyGroupName") String policyGroupName,
            @Param("policyName") String policyName,
            @Param("licenseKeyName") String licenseKeyName,
            @Param("status") String status,
            @Param("expiryStartDate") LocalDateTime expiryStartDate,
            @Param("expiryEndDate") LocalDateTime expiryEndDate,
            @Param("expiryPeriod") Integer expiryPeriod,
            Pageable pageable
    );
}
