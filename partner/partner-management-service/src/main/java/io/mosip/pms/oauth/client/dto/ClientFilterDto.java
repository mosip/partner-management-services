/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.oauth.client.dto;

import lombok.Data;

@Data
public class ClientFilterDto {
    private String partnerId;
    private String orgName;
    private String policyGroupName;
    private String policyName;
    private String clientName;
    private String status;
}
