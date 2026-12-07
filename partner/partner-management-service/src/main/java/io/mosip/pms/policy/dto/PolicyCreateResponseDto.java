/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import lombok.Data;
/**
 * <p> Encapsulates the response details of auth policy</p>
 * 
 * @author Nagarjuna Kuchi
 * @version 1.0
 */

@Data
public class PolicyCreateResponseDto {
	
	/**
	 * policy group id.
	 */
	private String id;
	
	/**
	 * policyGroupName
	 */
	
	private String policyGroupName;
	/**
	 * policy group name
	 */
	private String name;
	
	/**
	 * policy group description.
	 */
	private String desc;
	
	/**
	 * policy group status(Active or De-Active)
	 */
	private Boolean is_Active;
	
	/**
	 * Created By
	 */
	private String cr_by;	
	
	/**
	 * Created date and time
	 */
	private Timestamp cr_dtimes;
	
	/**
	 * Updated by
	 */
	private String up_by;
	
	/**
	 * Updated date and time
	 */
	private LocalDateTime upd_dtimes;

}
