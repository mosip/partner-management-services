/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.response.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class MappedDeviceDetailsReponse {		
	
	private String deviceDetailId;	
	
	private String sbiId;
	
	private String providerId;	
	
	private String providerName;

	private String make;
	
	private String model;
	
	private String deviceTypeCode;
	
	private String deviceSubTypeCode;
	
	private byte[] swBinaryHash;
	
	private String swVersion;

	private String crBy;

	private Timestamp crDtimes;

}
