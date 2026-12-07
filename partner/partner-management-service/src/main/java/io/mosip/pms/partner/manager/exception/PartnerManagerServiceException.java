/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.exception;

import io.mosip.pms.device.exception.BaseUncheckedException;

public class PartnerManagerServiceException extends BaseUncheckedException {

	private static final long serialVersionUID = 1L;

	public PartnerManagerServiceException() {
	}

	public PartnerManagerServiceException(String errorCode, String errorMessage) {
		super(errorCode, errorMessage);
	}
}
