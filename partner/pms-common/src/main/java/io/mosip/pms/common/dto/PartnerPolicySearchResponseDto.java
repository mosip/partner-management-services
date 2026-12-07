/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Data;

@Data
public class PartnerPolicySearchResponseDto implements Serializable{

	private static final long serialVersionUID = 1L;

	
	private String label;
	
	
	private String crBy;

	
	private Timestamp crDtimes;

	
	private Timestamp delDtimes;

	
	private Boolean isActive;

	
	private Boolean isDeleted;

	
	private String policyId;
	
	private String policyName;

	
	private String updBy;

	
	private Timestamp updDtimes;

	
	private Timestamp validFromDatetime;

	
	private Timestamp validToDatetime;

	
	private String partnerId;
	
	private String partnerName;
}
