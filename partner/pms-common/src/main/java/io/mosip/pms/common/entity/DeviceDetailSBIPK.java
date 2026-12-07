/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Data;

@Embeddable
@Data
public class DeviceDetailSBIPK implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1931522822517596895L;
	
	@Column(name = "device_detail_id")
	private String deviceDetailId;
	
	@Column(name = "sbi_id")
	private String sbiId;

}
