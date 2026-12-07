/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ApiKeyFilterDto {

    private String partnerId;

    private String partnerType;

    private String apiKeyLabel;

    private String orgName;

    private String policyName;

    private String policyGroupName;

    private String status;

    private Integer expiryPeriod;

}
