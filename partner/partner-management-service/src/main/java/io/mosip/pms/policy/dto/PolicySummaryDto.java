/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class PolicySummaryDto {

    @Schema(description = "Unique identifier for the policy", example = "12345")
    private String policyId;

    @Schema(description = "Type of the policy", example = "auth")
    private String policyType;

    @Schema(description = "Name of the policy", example = "abc")
    private String policyName;

    @Schema(description = "Description of the policy", example = "desc")
    private String policyDescription;

    @Schema(description = "Unique identifier for the policy group", example = "23456")
    private String policyGroupId;

    @Schema(description = "Name of the policy group", example = "abc")
    private String policyGroupName;

    @Schema(description = "Indicates status of the policy (activated, deactivated, draft)", example = "draft")
    private String status;

    @Schema(description = "Date and time when the record was created", example = "2024-08-01T14:30:00Z")
    private Date createdDateTime;
}
