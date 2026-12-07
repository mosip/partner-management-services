/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.exception;

import io.mosip.kernel.core.exception.BaseUncheckedException;

/**
 * @author Nagarjuna
 *
 */

public class ApiAccessibleException extends BaseUncheckedException {

	private static final long serialVersionUID = 1L;

	public ApiAccessibleException() {}
	
	public ApiAccessibleException(String errorCode, String errorMessage) {
		super(errorCode, errorMessage);
	}
}
