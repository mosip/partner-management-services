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
public class ClientDetailCreateRequestV3 extends ClientDetailCreateRequest{

    private Map<String, String> clientNameLangMap;

    private AdditionalConfigDto additionalConfig;

    public ClientDetailCreateRequestV3(String name, String policyId, Map<String, Object> publicKey, String authPartnerId,
                                       String logoUri, List<String> redirectUris, List<String> grantTypes, List<String> clientAuthMethods,
                                       Map<String, String> clientNameLangMap, AdditionalConfigDto additionalConfig) {
        super(name, policyId, publicKey, authPartnerId, logoUri, redirectUris, grantTypes, clientAuthMethods);
        this.clientNameLangMap = clientNameLangMap;
        this.additionalConfig = additionalConfig;
    }

}
