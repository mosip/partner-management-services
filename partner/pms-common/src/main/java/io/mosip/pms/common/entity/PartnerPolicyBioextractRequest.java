/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.entity;

import java.io.Serializable;
import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

/**
 * Entity for {@code pms.partner_policy_bioextract_request}.
 */
@Data
@Entity
@Table(name = "partner_policy_bioextract_request")
public class PartnerPolicyBioextractRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private String id;

	@Column(name = "partner_policy_request_id", nullable = false)
	private String partnerPolicyRequestId;

	@Column(name = "part_id", nullable = false)
	private String partId;

	@Column(name = "policy_id", nullable = false)
	private String policyId;

	@Column(name = "attribute_name", nullable = false)
	private String attributeName;

	@Column(name = "extractor_provider", nullable = false)
	private String extractorProvider;

	@Column(name = "extractor_provider_version")
	private String extractorProviderVersion;

	@Column(name = "biometric_modality", nullable = false)
	private String biometricModality;

	@Column(name = "biometric_sub_types")
	private String biometricSubTypes;

	@Column(name = "credential_data_format")
	private String credentialDataFormat;

	@Column(name = "status_code", nullable = false)
	private String statusCode;

	@Column(name = "cr_by", nullable = false)
	private String crBy;

	@Column(name = "cr_dtimes", nullable = false)
	private Timestamp crDtimes;

	@Column(name = "upd_by")
	private String updBy;

	@Column(name = "upd_dtimes")
	private Timestamp updDtimes;
}
