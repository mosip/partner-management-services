/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

/**
 * <p> Defines an object to provide user details from MOSIP as per the policy.</p>
 *  
 *  <p>
 *  Note: While creating auth policies allowedKycAttributes should contain parameters name as defined below.</br>
 *  attributeName, required.</br>
 *  ex: {"attributeName":"fullName","required":true}</br>
 *  </p>
 *  
 * @author Nagarjuna Kuchi
 * @version 1.0
 *
 */
@Data
public class ShareableAttributesDto {
    
	/**
	 * <p> A piece of information which determines the properties of a field or tag in a display. </p>
	 */
	@NotBlank(message = "attributeName should not be empty in shareableAttributes.")
	public String attributeName;	
	
	/**
	 * 
	 */
	//public String group;
	
	/**
	 * 
	 */
	//public List<SourceDto> source;
	
	/**
	 * Tells feature enable or disable.
	 */
	@NotBlank(message = "encrypted should contain 'true' or 'false' values in shareableAttributes.")
	public boolean encrypted;
	
	/**
	 * 
	 */
	public String format;
}
