/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.oauth.client.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class ClientDetailV2 extends ClientDetail {

    private String policyGroupName;
    private String policyGroupDescription;
    private String policyDescription;
    private Map<String, String> clientNameLangMap;
    private AdditionalConfigDto additionalConfig;
    private LocalDateTime createdDateTime;
}
