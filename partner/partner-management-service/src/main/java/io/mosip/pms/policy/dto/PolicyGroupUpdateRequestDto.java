/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class PolicyGroupUpdateRequestDto {

	@NotBlank(message="value is empty or null")
	@Size(min = 1, max = 128, message = "Length should be between 1 and 128 chars")
	private String name;
	
	@NotBlank(message="value is empty or null")
	@Size(min = 1, max = 256, message = "Length should be between 1 and 256 chars")
	private String desc;
	
	private Boolean isActive;
}
