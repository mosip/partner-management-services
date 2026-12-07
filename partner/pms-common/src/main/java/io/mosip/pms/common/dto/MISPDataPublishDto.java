/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class MISPDataPublishDto {

	private String mispId;
	
	private String licenseKey;
	
	private LocalDateTime mispCommenceOn;
	
	private LocalDateTime mispExpiresOn;
	
	private String mispStatus;
}
