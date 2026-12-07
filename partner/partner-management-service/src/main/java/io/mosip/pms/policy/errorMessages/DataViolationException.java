/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.errorMessages;

import io.mosip.kernel.core.exception.BaseUncheckedException;

public class DataViolationException extends BaseUncheckedException {	

	private static final long serialVersionUID = -5811206135953350643L;
	
	public DataViolationException(String errorCode, String errorMessage)
	{
		super(errorCode, errorMessage);
	}
	
	public DataViolationException(String errorCode, String errorMessage, Throwable rootCause)
	{
		super(errorCode, errorMessage, rootCause);
	}

}
