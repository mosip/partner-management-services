/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.mosip.pms.common.entity.PartnerPolicyCredentialTypeRequest;

@Repository
public interface PartnerPolicyCredentialTypeRequestRepository extends JpaRepository<PartnerPolicyCredentialTypeRequest, String> {
	boolean existsByPartnerPolicyRequestId(String partnerPolicyRequestId);

	Optional<PartnerPolicyCredentialTypeRequest> findFirstByPartnerPolicyRequestIdOrderByCrDtimesAsc(String partnerPolicyRequestId);

	List<PartnerPolicyCredentialTypeRequest> findByPartnerPolicyRequestId(String partnerPolicyRequestId);

	List<PartnerPolicyCredentialTypeRequest> findByPartnerPolicyRequestIdAndStatusCode(
			String partnerPolicyRequestId, String statusCode);
}

