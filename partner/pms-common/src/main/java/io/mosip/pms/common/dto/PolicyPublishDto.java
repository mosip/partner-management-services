/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import java.time.LocalDateTime;

import org.json.simple.JSONObject;

import lombok.Data;

@Data
public class PolicyPublishDto {

	private String policyId;
	
	private JSONObject policy;
	
	private String policyName;
	
	private String policyStatus;
	
	private String policyDescription;
	
	private LocalDateTime policyCommenceOn;
	
	private LocalDateTime policyExpiresOn;
	
}
