/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
public class ApprovedPolicyDto {
    private String partnerId;
    private String partnerType;
    private String policyGroupId;
    private String policyGroupDescription;
    private String policyGroupName;
    List<ActivePolicyDto> activePolicies;
}