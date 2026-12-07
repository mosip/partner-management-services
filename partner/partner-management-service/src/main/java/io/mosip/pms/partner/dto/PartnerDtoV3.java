/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class PartnerDtoV3 {
    @Schema(description = "Unique identifier for the partner", example = "partner123")
    private String partnerId;

    @Schema(description = "Type of partner", example = "AUTH_PARTNER")
    private String partnerType;

    @Schema(description = "Unique identifier for the policy group", example = "policyGroup456")
    private String policyGroupId;

    @Schema(description = "Name of the policy group", example = "Compliance Policies")
    private String policyGroupName;

    @Schema(description = "Description of the policy group", example = "Group of policies related to regulatory compliance and standards")
    private String policyGroupDescription;
}
