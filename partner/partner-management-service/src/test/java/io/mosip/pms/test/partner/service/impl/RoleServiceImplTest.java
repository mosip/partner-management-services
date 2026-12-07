/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.test.partner.service.impl;

import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.junit4.SpringRunner;

import io.mosip.pms.common.dto.RoleExtnDto;
import io.mosip.pms.partner.service.impl.RoleServiceImpl;

@RunWith(SpringRunner.class)
@SpringBootTest
public class RoleServiceImplTest {

	@Autowired
	RoleServiceImpl roleServiceImpl;

	@Autowired
	private Environment environment;
	
	@Test
	public void getUIRequiredRoles() {
		RoleExtnDto dto = new RoleExtnDto();
		dto = roleServiceImpl.getUIRequiredRoles();
		List<String> roles = dto.getRoles();
		assertTrue(roles != null && !roles.isEmpty());
		String required = environment.getProperty("mosip.pms.ui.required.roles");
		assertTrue(required != null && !required.isBlank());
		for (String expected : required.split(",")) {
			assertTrue(roles.contains(expected));
		}
	}
}
