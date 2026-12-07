/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationRequestDto {
	
	@NotBlank(message = "should not be null or empty")
	private String userName;

	private String firstName;

	private String lastName;

	@NotBlank(message = "should not be null or empty")
	private String contactNo;

	@NotBlank(message = "should not be null or empty")
	private String emailID;	

	private String organizationName;

	private String role;
	
	private String partnerId;

	private String userPassword;
}
