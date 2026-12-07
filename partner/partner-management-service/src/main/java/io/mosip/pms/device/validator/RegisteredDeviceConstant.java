/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.validator;

public class RegisteredDeviceConstant {
	public static final String REGISTRATION = "Registration";
	public static final String AUTH = "Auth";
	static final String PURPOSEARR[] = { REGISTRATION, AUTH };

	// PurposeValidator values
	public static final String REGISTERED = "registered";
	public static final String RETIRED = "retired";
	public static final String REVOKED = "revoked";
	static final String STATUSARR[] = { REGISTERED, RETIRED, REVOKED };

	// TypeValidator values
	public static final String FINGERPRINT = "Fingerprint";
	public static final String SLAB_FINGERPRINT = "Slab Fingerprint";
	public static final String IRIS_MONOCULAR = "Iris Monocular";
	public static final String IRIS_BINOCULAR = "Iris Binocular";
	public static final String FACE = "Face";
	static final String TYPEARR[] = { FINGERPRINT, SLAB_FINGERPRINT, IRIS_MONOCULAR, IRIS_BINOCULAR, FACE };

	// CertificateLevelValidator values
	public static final String L0 = "L0";
	public static final String L1 = "L1";
	public static final String L2 = "L2";
	static final String CERTIFICATELEVELARR[] = { L0, L1, L2 };
}
