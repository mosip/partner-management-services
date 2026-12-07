/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import lombok.Data;

@Data
public class SbiDetailsDto {
    private String sbiId;
    private String sbiVersion;
    private String partnerId;
    private String expiryDateTime;
    private String expiryPeriod;
    private String sbiBinaryHash;
    private String sbiCreationDate;
}
