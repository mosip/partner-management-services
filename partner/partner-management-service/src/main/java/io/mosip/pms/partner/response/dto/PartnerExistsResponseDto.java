/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import lombok.Data;

import java.util.List;

@Data
public class PartnerExistsResponseDto {

    private boolean partnerExists;

    private boolean duplicateExists;

    private String message;

    private List<String> policyRequiredPartnerTypes;
}
