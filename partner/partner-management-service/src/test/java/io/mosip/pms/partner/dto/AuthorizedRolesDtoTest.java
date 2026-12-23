package io.mosip.pms.partner.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;

import org.junit.Test;

public class AuthorizedRolesDtoTest {

	@Test
	public void removeDuplicateRoles_keepsFirstOccurrenceOrder() {
		AuthorizedRolesDto dto = new AuthorizedRolesDto();
		dto.setPostoidcclient(Arrays.asList("PARTNER_ADMIN", "PARTNER", "PARTNER_ADMIN", "PARTNER"));
		dto.setGetallpolicies(Arrays.asList("B", "A", "B"));
		dto.setGetpolicygroups(Arrays.asList("X"));

		dto.removeDuplicateRoles();

		assertEquals(Arrays.asList("PARTNER_ADMIN", "PARTNER"), dto.getPostoidcclient());
		assertEquals(Arrays.asList("B", "A"), dto.getGetallpolicies());
		assertEquals(Arrays.asList("X"), dto.getGetpolicygroups());
	}

	@Test
	public void removeDuplicateRoles_leavesNullAsNull() {
		AuthorizedRolesDto dto = new AuthorizedRolesDto();
		dto.removeDuplicateRoles();
		assertNull(dto.getPostoidcclient());
	}
}
