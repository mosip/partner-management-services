/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import lombok.Data;

/**
 * 
 * @author Nagarjuna
 *
 */

@Data
public class PolicyDetailsDto {

	private String policyGroupId;
	
	private String policyGroupName;
	
	private String Id;
	
	private String name;
	
	private String descr;
	
	private String policyType;
}
