/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import java.util.List;

import io.mosip.pms.common.request.dto.ErrorResponse;
import lombok.Data;

@Data
public class DataShareResponseDto {

	/** The id. */
	private String id;
	
	/** The ver. */
	private String version;
	
	/** The timestamp. */
	private String responsetime;
	
	 private DataShareDto dataShare;
	 
	 private List<ErrorResponse> errors;
}
