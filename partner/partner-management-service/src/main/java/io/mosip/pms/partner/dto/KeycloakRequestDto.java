/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class KeycloakRequestDto {

	@JsonInclude(value = Include.NON_NULL)
	private String username;

	@JsonInclude(value = Include.NON_NULL)
	private String firstName;

	@JsonInclude(value = Include.NON_NULL)
	private String email;

	@JsonInclude(value = Include.NON_EMPTY)
	private Map<String, List<Object>> attributes;

	@JsonInclude(value = Include.NON_EMPTY)
	private List<KeycloakPasswordDTO> credentials;

	@JsonInclude(value = Include.NON_EMPTY)
	private List<String> realmRoles;

	private boolean enabled;
}
