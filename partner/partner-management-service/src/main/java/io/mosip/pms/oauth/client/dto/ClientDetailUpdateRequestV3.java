/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.oauth.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDetailUpdateRequestV3 extends ClientDetailUpdateRequest {

    private Map<String, String> clientNameLangMap;

    private AdditionalConfigDto additionalConfig;

    public ClientDetailUpdateRequestV3(String logoUri, List<String> redirectUris, String status, List<String> grantTypes, String clientName, List<String> clientAuthMethods,
                                       Map<String, String> clientNameLangMap,
                                       AdditionalConfigDto additionalConfig) {
        super(logoUri, redirectUris, status, grantTypes, clientName, clientAuthMethods);
        this.clientNameLangMap = clientNameLangMap;
        this.additionalConfig = additionalConfig;
    }
}
