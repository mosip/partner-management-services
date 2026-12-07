/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Data
@Getter
@Setter
public class PolicyDto {
    private String partnerId;
    private String partnerType;
    private String policyName;
    private Date createDate;
    private String status;
    private String policyGroupId;
    private String policyGroupDescription;
    private String policyGroupName;
    private String policyId;
    private String policyDescription;
    private String partnerComments;
    private Date updDtimes;
}