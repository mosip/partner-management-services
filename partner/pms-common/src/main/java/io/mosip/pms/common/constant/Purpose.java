/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.constant;

public enum Purpose {
	REGISTRATION("REGISTRATION"),AUTH("AUTH");
	
	private String purpose;

	private Purpose(String purpose) {
		this.purpose = purpose;
	}

	@Override
	public String toString() {
		return purpose;
	}
}
