/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.misp.exception;

import io.mosip.kernel.core.exception.BaseUncheckedException;
import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.pms.common.util.PMSLogger;

public class MISPServiceException extends BaseUncheckedException {
	
	private static final Logger logger = PMSLogger.getLogger(MISPServiceException.class);
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -816564124301416073L;

	public MISPServiceException(String errorCode, String errorMessage)
	{		
		super(errorCode, errorMessage);
		logger.error(errorCode,errorMessage);
	}
	
	public MISPServiceException(String errorCode, String errorMessage, Throwable rootCause)
	{
		super(errorCode, errorMessage, rootCause);
		logger.error(errorCode,errorMessage);
	}

	public MISPServiceException(String errorCode, Exception e) {
		super(errorCode,errorCode,e);		
	}
}
