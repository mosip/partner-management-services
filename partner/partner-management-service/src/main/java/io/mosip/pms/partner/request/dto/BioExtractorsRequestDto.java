/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.request.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BioExtractorsRequestDto {

	@Valid
	@NotNull(message = "extractors is missing")
	@NotEmpty(message = "extractors must not be empty")
	private List<@NotNull @Valid BioExtractorsDto> extractors;
}

