/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.response.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RegistrationSubTypeDto {

	private String code;

	private String deviceType;

	private String name;

	private String desciption;

	private boolean isActive;

	private Boolean isDeleted;

	private String crBy;

	private LocalDateTime crDtimes;

	private LocalDateTime delDtimes;

	private String updBy;

	private LocalDateTime updDtimes;

}
