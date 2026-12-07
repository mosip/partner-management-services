/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DeactivatePolicyResponseDto {

    @Schema(description = "Unique identifier for the policy", example = "12345")
    private String policyId;

    @Schema(description = "Indicates whether the policy is active (true if active, false otherwise)", example = "true")
    private Boolean isActive;
}
