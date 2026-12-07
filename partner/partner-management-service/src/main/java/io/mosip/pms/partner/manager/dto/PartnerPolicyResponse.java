/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import java.time.LocalDateTime;

import org.json.simple.JSONObject;

import lombok.Data;

@Data
public class PartnerPolicyResponse {

	private String policyId;
	
	private String policyName;
	
	private String policyDescription;
	
	private boolean policyStatus;
	
	private JSONObject policy;
	
	private String partnerId;
	
	private String partnerName;
	
	private LocalDateTime mispExpiresOn;	
	
	private LocalDateTime apiKeyExpiresOn;
	
	private LocalDateTime policyExpiresOn;
	
	private String certificateData;	
}
