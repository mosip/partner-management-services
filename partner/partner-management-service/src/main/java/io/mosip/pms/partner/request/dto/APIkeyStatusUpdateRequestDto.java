/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.request.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class APIkeyStatusUpdateRequestDto {

	@NotBlank
	private String label;
	
	@NotBlank(message="value is empty or null")
	private String status;
}
