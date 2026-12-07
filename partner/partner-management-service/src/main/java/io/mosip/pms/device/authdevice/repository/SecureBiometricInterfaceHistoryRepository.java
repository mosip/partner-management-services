/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.device.authdevice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.mosip.pms.device.authdevice.entity.SecureBiometricInterfaceHistory;

@Repository
public interface SecureBiometricInterfaceHistoryRepository extends JpaRepository<SecureBiometricInterfaceHistory, String>{

}
