/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BioextractorConfigurationDetailDto {

	private String id;

	private String configName;

	private String bioextractorProviderName;

	private String bioextractorProviderVersion;

	private String bioModality;

	private String attributeName;

	private String credentialDataFormat;

	private LocalDateTime createdDateTime;
}
