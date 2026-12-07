/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class APIKeyUpdateRequestDto {

	@Schema(description = "Status of the API key. Use 'De-active' to deactivate the API key", example = "De-active")
	private String status;
	
	@Schema(description = "Expiry date and time for the API key", example = "2024-12-31T23:59:59.000Z")
	private OffsetDateTime expiryDateTime;
}

