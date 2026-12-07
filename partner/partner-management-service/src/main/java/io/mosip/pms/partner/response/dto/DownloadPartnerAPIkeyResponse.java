/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * @author sanjeev.shrivastava
 *
 */

@Data
public class DownloadPartnerAPIkeyResponse {
		
		private String apiRequestKey;
		private String partnerAPIKey;
		private String apikeyReqStatus;
		private boolean apikeyStatus;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
		private Timestamp validityTill;
}
