/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import lombok.Data;

@Data
public class ApikeyRequests {
	
	private String partnerID;
	private String status;
	private String organizationName;
	private String policyId;
	private String policyDesc;
	private String apiKeyReqNo;
}
