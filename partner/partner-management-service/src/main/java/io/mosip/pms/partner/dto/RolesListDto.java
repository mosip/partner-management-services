/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import java.io.Serializable;
import java.util.List;

/**
 * @since 1.2.0
 */
public class RolesListDto implements Serializable {
	private static final long serialVersionUID = -5863653796023079898L;

	List<Role> roles;

	public List<Role> getRoles() {
		return roles;
	}

	public void setRoles(List<Role> roles) {
		this.roles = roles;
	}

}
