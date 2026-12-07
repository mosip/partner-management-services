/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import io.mosip.pms.common.entity.Partner;

/**
 * Repository class for create partner id.
 *
 * @author sanjeev.shrivastava
 */

@Repository
public interface PartnerServiceRepository extends JpaRepository<Partner, String> {

    @Query(value = "select * from partner ppr where ppr.name=?", nativeQuery = true)
    public Partner findByName(String name);

    @Query(value = "select * from partner ppr where ppr.id=? and (ppr.is_deleted is null or ppr.is_deleted = false) and ppr.is_active = true", nativeQuery = true)
    public Partner findByIdAndIsDeletedFalseorIsDeletedIsNullAndIsActiveTrue(String deviceProviderId);

    @Query(value = "select * from partner ppr where ppr.email_id=? and (ppr.is_deleted is null or ppr.is_deleted = false)", nativeQuery = true)
    public Partner findByEmailId(String emailId);

    @Query("SELECT p FROM Partner p WHERE p.emailIdHash = :emailIdHash AND (p.isDeleted IS NULL OR p.isDeleted = false)")
    Partner findByEmailIdHash(@Param("emailIdHash") String emailIdHash);

    Partner findByIdAndIsActiveIsTrue(String id);

    @Query(value = "select * from partner ppr where ppr.id IN :partnerIds and (ppr.is_deleted is null or ppr.is_deleted = false) and ppr.is_active = true", nativeQuery = true)
    List<Partner> findByPartnerIds(@Param("partnerIds") List<String> partnerIds);

    @Query(value = "select p.id from partner p where lower(p.name) like lower(concat('%', concat(?1, '%')))", nativeQuery = true)
    List<String> findByNameIgnoreCase(String name);

    @Query(value = "select * from partner ppr where ppr.user_id=?", nativeQuery = true)
    public List<Partner> findByUserId(String userId);

    @Query("SELECT p FROM Partner p " +
            "WHERE p.userId = :userId " +
            "AND (p.approvalStatus = :status) " +
            "AND (:partnerType IS NULL OR p.partnerTypeCode = :partnerType) " +
            "AND ((:policyGroupAvailable IS NULL) " +
            "OR (:policyGroupAvailable = TRUE AND p.policyGroupId IS NOT NULL) " +
            "OR (:policyGroupAvailable = FALSE AND p.policyGroupId IS NULL))")
    public List<Partner> findPartnersByUserIdAndStatusAndPartnerTypeAndPolicyGroupAvailable(
            @Param("status") String status,
            @Param("userId") String userId,
            @Param("partnerType") String partnerType,
            @Param("policyGroupAvailable") Boolean policyGroupAvailable);

    @Query("SELECT p FROM Partner p " +
            "WHERE p.approvalStatus = :status " +
            "AND (:partnerType IS NULL OR p.partnerTypeCode = :partnerType) " +
            "AND ((:policyGroupAvailable IS NULL) " +
            "OR (:policyGroupAvailable = TRUE AND p.policyGroupId IS NOT NULL) " +
            "OR (:policyGroupAvailable = FALSE AND p.policyGroupId IS NULL))")
    public List<Partner> findPartnersByStatusAndPartnerTypeAndPolicyGroupAvailable(
            @Param("status") String status,
            @Param("partnerType") String partnerType,
            @Param("policyGroupAvailable") Boolean policyGroupAvailable);
    
    @Query(value = "select * from partner ppr where (ppr.is_deleted is null or ppr.is_deleted = false) and ppr.is_active = true", nativeQuery = true)
    public List<Partner> findAllByIsDeletedFalseorIsDeletedIsNullAndIsActiveTrue();

    @Query(value = "select * from partner ppr where (ppr.is_deleted is null or ppr.is_deleted = false) and ppr.is_active = true and ppr.approval_status = 'approved' and ppr.partner_type_code=?", nativeQuery = true)
    public List<Partner> findAllApprovedActivePartnersByPartnerTypeCode(String partnerTypeCode);

    @Query(value = "SELECT * FROM partner p WHERE p.email_id_hash IS NULL", nativeQuery = true)
    List<Partner> findPartnersWithNullEmailHash();
}
