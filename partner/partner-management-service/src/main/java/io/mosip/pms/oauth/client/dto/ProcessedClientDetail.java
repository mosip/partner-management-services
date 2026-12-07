/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.oauth.client.dto;

import io.mosip.pms.common.entity.AuthPolicy;
import io.mosip.pms.common.entity.Partner;
import io.mosip.pms.common.entity.ClientDetail;
import lombok.Data;

@Data
public class ProcessedClientDetail {
	
	private ClientDetail clientDetail;
	private Partner partner;
	private AuthPolicy policy;
	
}
