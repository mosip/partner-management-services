/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.oauth.client.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OidcClientDto {
    private String UserId;
    private String partnerId;
    private String oidcClientId;
    private String oidcClientName;
    private String policyGroupId;
    private String policyGroupName;
    private String policyGroupDescription;
    private String policyId;
    private String policyName;
    private String policyNameDescription;
    private String relyingPartyId;
    private String logoUri;
    private List<String> redirectUris;
    private String publicKey;
    private String status;
    private List<String> grantTypes;
    private LocalDateTime crDtimes;
    private LocalDateTime updDtimes;
    private List<String> clientAuthMethods;
}
