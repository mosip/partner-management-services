/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import io.mosip.pms.common.response.dto.ResponseWrapperV2;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonPropertyOrder({ "id", "version", "responseTime", "metadata", "partnerPolicyRequestId", "statusCode", "response", "errors" })
public class CredentialTypesResponseWrapperV2 extends ResponseWrapperV2<CredentialTypesResponseDto> {

	@JsonInclude(JsonInclude.Include.NON_NULL)
	private String partnerPolicyRequestId;

	@JsonInclude(JsonInclude.Include.NON_NULL)
	private String statusCode;
}

