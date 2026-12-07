/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class ApiKeyRequestSummaryV2Dto {

    @Schema(description = "Unique identifier for the partner", example = "partner123")
    private String partnerId;

    @Schema(description = "Label of the API key", example = "Sample API Key")
    private String apiKeyLabel;

    @Schema(description = "Name of the partner organization", example = "Organization ABC")
    private String orgName;

    @Schema(description = "Name of the associated policy", example = "Access Control Policy")
    private String policyName;

    @Schema(description = "Id of the associated policy", example = "123")
    private String policyId;

    @Schema(description = "Description of the policy name the partner has selected", example = "policy for authentication")
    private String policyDescription;

    @Schema(description = "Unique identifier for the policy group", example = "policyGroup789")
    private String policyGroupId;

    @Schema(description = "Name of the policy group", example = "Security Policies")
    private String policyGroupName;

    @Schema(description = "Description of the policy group the partner has selected", example = "PolicyGroup123")
    private String policyGroupDescription;

    @Schema(description = "Type of partner (e.g., Auth_Partner, Manual_Adjudication)", example = "Auth_Partner")
    private String partnerType;

    @Schema(description = "Status of the API key (e.g., activated, deactivated)", example = "activated")
    private String status;

    @Schema(description = "Date and time when the API key was created", example = "2024-08-01T14:30:00Z")
    private Date createdDateTime;

    @Schema(description = "Date and time when the API key expires", example = "2024-08-01T14:30:00Z")
    private Date apiKeyExpiryDateTime;

    @Schema(description = "Indicates whether the API key is expired (true if expired, false otherwise)", example = "false")
    private Boolean isApiKeyExpiredStatus;
}
