/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Data;

@Data
public class DataShareDto {
	
	  /** The url. */
    private String url;

    /** The valid for in minutes. */
    private int validForInMinutes;

    /** The transactions allowed. */
    private int transactionsAllowed;


    /** The policy id. */
    private String policyId;

    /** The subscriber id. */
    private String subscriberId;

    /** The signature. */
    private String signature;

}
