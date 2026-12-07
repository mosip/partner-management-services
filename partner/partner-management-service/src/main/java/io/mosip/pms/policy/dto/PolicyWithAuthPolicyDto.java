/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import java.util.List;

import io.mosip.pms.common.entity.PolicyGroup;
import lombok.Data;

/**
 *  
 * @author Nagarjuna Kuchi
 *
 */
@Data
public class PolicyWithAuthPolicyDto {

	private PolicyGroup policyGroup;
	
	private List<PolicyDto> policies;
}
