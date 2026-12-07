/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import lombok.Data;

/**
 * <p> Holds the response of policy update.</p>
 * 
 * @author Nagarjuna Kuchi
 * @version 1.0
 *
 */
@Data
public class PolicyStatusUpdateResponseDto {

	/**
	 * Contains information regarding the policy update.(Active or DeActive).
	 */
	private String message;
}
