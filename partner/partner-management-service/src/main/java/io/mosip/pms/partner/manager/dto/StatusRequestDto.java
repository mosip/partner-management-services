/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author sanjeev.shrivastava
 *
 */
@Data
public class StatusRequestDto {
	
		@NotBlank(message="value is empty or null")
		public String status;
}
