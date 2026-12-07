/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class PartnersPolicyMappingRequest {
	
		@NotNull(message = "Please provide oldPolicyID")
		public String oldPolicyID;
		@NotNull(message = "Please provide newPolicyID")
		public String newPolicyID;
}
