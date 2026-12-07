/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.exception;

import java.util.List;


import io.mosip.kernel.core.exception.ServiceError;

public class DeviceValidationException extends BaseUncheckedException {
	
	private static final long serialVersionUID = 8764526395763989084L;

	private List<ServiceError> errors;

	public DeviceValidationException(List<ServiceError> errors) {
		this.errors = errors;
	}

	public List<ServiceError> getErrors() {
		return errors;
	}

}
