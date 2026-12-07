/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import lombok.Data;

/**
 * @author sanjeev.shrivastava
 *
 */

@Data
public class RetrievePartnerDetailsResponse {
		
	private String partnerID;
	private String status;
	private String organizationName;
	private String contactNumber;
	private String emailId;
	private String address;
	private String partnerType;
	private String policyGroup;
	private Boolean isActive;
}
