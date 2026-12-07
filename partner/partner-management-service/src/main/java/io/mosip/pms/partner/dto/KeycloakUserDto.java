/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Data;

/**
 * DTO is used for fetching user details from Keycloak.
 */
@Data
public class KeycloakUserDto {

    private String username;
    private String email;
    private String firstName;
    private String lastName;

}
