/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.misp.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class MISPLicenseResponseDto {

	private String providerId;
	
	private String licenseKey;
	
	private String licenseKeyStatus;
	
	private LocalDateTime licenseKeyExpiry; 
}
