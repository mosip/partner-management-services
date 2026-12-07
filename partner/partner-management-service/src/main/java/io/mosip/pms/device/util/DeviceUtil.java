/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.util;

import java.security.SecureRandom;

public class DeviceUtil {

	/**
	 * 
	 * @return
	 */
	public static String generateId(){
		SecureRandom random = new SecureRandom();
		return random.nextInt((100000)) + "";
	}
}
