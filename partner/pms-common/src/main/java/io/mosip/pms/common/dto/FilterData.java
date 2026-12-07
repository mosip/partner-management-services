/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import lombok.Data;

@Data
public class FilterData {
	private String fieldCode;
	private String fieldValue;

	public FilterData(String fieldCode, String fieldValue) {
		this.fieldCode = fieldCode;
		this.fieldValue = fieldValue;
	}
	
	public FilterData(String fieldCode, String fieldValue, String extColumn1, String extColumn2) {
		this.fieldCode = fieldCode;
		this.fieldValue = extColumn1 +" " + extColumn2;
	}
}
