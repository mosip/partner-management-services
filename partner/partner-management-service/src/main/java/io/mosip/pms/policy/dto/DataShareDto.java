/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.dto;

import lombok.Data;

/**
 * For data share policies
 * @author Nagarjuna
 *
 */
@Data
public class DataShareDto {

	private String validForInMinutes;
	
	private String transactionsAllowed;
	
	private String encryptionType;
	
	private String shareDomain;
	
	private String typeOfShare;
	
	//private String source;
}
