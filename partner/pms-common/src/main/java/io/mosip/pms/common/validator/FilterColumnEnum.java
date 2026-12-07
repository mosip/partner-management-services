/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.validator;

public enum FilterColumnEnum {

	UNIQUE("unique"), ALL("all"), EMPTY("");

	private String filterColumn;

	private FilterColumnEnum(String filterColumn) {
		this.filterColumn = filterColumn;
	}

	@Override
	public String toString() {
		return filterColumn;
	}
}