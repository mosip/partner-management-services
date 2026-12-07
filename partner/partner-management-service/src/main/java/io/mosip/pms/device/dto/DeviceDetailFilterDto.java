/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.dto;

import lombok.Data;

@Data
public class DeviceDetailFilterDto {
    private String deviceId;
    private String partnerId;
    private String orgName;
    private String deviceType;
    private String deviceSubType;
    private String status;
    private String make;
    private String model;
    private String sbiId;
    private String sbiVersion;

}
