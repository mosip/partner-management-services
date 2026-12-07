/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.dto;

import lombok.Data;

@Data
public class FtmChipFilterDto {
    private String partnerId;
    private String orgName;
    private String ftmId;
    private String make;
    private String model;
    private String status;
}