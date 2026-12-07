/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import lombok.Data;

@Data
public class KeyValuePair<String, V> {
	
	public KeyValuePair(String key,V value) {
		this.key = key;
		this.value = value;
	}
	
	private String key;
	
	private V value;

}
