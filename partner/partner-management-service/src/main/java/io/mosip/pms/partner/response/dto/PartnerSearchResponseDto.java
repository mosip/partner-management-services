/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerSearchResponseDto {

	private String id;

	private String address;

	private String contactNo;

	private String crBy;

	private Timestamp crDtimes;

	private Timestamp delDtimes;

	private String emailId;

	private Boolean isActive;

	private Boolean isDeleted;

	private String name;

	private String policyGroupId;

	private String certificateAlias;

	private String partnerTypeCode;

	private String approvalStatus;

	private String updBy;

	private Timestamp updDtimes;

	private String userId;
	
	private String langCode;
}
