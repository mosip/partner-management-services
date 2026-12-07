/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.mosip.pms.common.entity.AuthPolicyH;
import io.mosip.pms.common.entity.AuthPolicyHPK;

/**
 * @author Nagarjuna Kuchi
 *
 */
public interface AuthPolicyHRepository extends JpaRepository<AuthPolicyH, AuthPolicyHPK> {

}
