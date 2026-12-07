/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import java.util.List;

import lombok.Data;

import io.mosip.pms.partner.request.dto.BioExtractorsDto;

@Data
public class BioExtractorsResponseDto {
	private List<BioExtractorsDto> extractors;
}

