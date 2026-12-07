/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotificationDto {

	private String emailId;

	private String partnerId;

	private String partnerName;

	private String partnerStatus;

	private String policyId;

	private String policyName;

	private String policyStatus;

	private String apiKey;

	private String apiKeyStatus;

	private LocalDateTime apiKeyExpiryDate;

	private LocalDateTime policyExpiryDateTime;

	private String emailSubjectTemplate;

	private String emailBodyTemplate;
	
	private String langCode;
}