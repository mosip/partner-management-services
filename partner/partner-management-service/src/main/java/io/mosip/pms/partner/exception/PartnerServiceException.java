/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.exception;

import io.mosip.pms.device.exception.BaseUncheckedException;

public class PartnerServiceException extends BaseUncheckedException{
	
	private static final long serialVersionUID = 1L;

	public PartnerServiceException() {}
	
	public PartnerServiceException(String errorCode, String errorMessage) {
		super(errorCode, errorMessage);
	}
}
