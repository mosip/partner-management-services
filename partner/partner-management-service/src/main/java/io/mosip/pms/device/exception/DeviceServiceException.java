/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.exception;

import io.mosip.kernel.core.exception.BaseUncheckedException;

public class DeviceServiceException extends BaseUncheckedException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5802805689689326166L;

	public DeviceServiceException(String errorCode, String errorMessage) {
		super(errorCode, errorMessage);
	}
}
