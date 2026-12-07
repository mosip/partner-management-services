/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.response.dto;

import java.io.Serializable;

import lombok.Data;

@Data
public class IdDto implements Serializable{
	private static final long serialVersionUID = 1L;

	
	private String id;


	public IdDto() {
		super();
		// TODO Auto-generated constructor stub
	}


	public IdDto(String id) {
		super();
		this.id = id;
	}


	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}
}
