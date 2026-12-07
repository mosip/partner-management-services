/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.misp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MISPLicenseResponseDtoV2 {

    private String mispLicenseId;

    private String partnerId;

    private String policyId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String licenseKey;

    private String licenseKeyName;

    private String status;

    private LocalDateTime expiryDateTime;
}
