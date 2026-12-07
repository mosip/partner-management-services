/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.misp.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MISPRegenerateRequestDto {

    private String policyId;
    private String licenseKeyName;
    private LocalDate expiryDate;
}
