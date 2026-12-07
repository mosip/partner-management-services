/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import java.util.List;

import lombok.Data;

@Data
public class ClientPublishDto {

	private String clientId;
	
	private String clientName;
	
	private String clientStatus;
	
	private List<String> userClaims;
	
	private List<String> authContextRefs;
	
	private List<String> clientAuthMethods;
}
