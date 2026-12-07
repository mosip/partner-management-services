/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import java.util.List;

import lombok.Data;

@Data
public class Policies {

	/** The list of auth type attributes. */
	private List<AuthPolicyAttributes> authPolicies;
	
	/** The list of KYC attributes. */
	private List<KYCAttributes> allowedKycAttributes;
	
	/** */
	private String authTokenType;
}
