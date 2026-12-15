package io.mosip.pms.test.partner.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import io.mosip.kernel.openid.bridge.model.AuthUserDetails;
import io.mosip.kernel.openid.bridge.model.MosipUserDto;
import io.mosip.pms.common.dto.FilterValueDto;
import io.mosip.pms.common.dto.SearchFilter;
import io.mosip.pms.common.exception.RequestException;
import io.mosip.pms.common.helper.SearchHelper;
import io.mosip.pms.partner.util.PartnerHelper;

@RunWith(MockitoJUnitRunner.Silent.class)
public class PartnerHelperOwnershipFilterTest {

	private static final String OWNER_COLUMN = "deviceProviderId";

	@InjectMocks
	private PartnerHelper partnerHelper;

	@Mock
	private SearchHelper searchHelper;

	@Mock
	private SecurityContext securityContext;

	@Mock
	private Authentication authentication;

	@Before
	public void setUp() {
		MosipUserDto userDto = new MosipUserDto();
		userDto.setUserId("logged-in-user");
		userDto.setMail("user@example.com");
		AuthUserDetails userDetails = new AuthUserDetails(userDto, "token");
		Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
		Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
		SecurityContextHolder.setContext(securityContext);
	}

	@After
	public void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void restrictFilterValues_leavesRequestAloneForOwnershipExemptRoles() {
		Mockito.when(searchHelper.isLoggedInUserFilterRequired()).thenReturn(false);
		FilterValueDto dto = new FilterValueDto();

		partnerHelper.restrictFilterValuesToLoggedInUser(dto, OWNER_COLUMN);

		assertNull(dto.getOptionalFilters());
		Mockito.verify(searchHelper, Mockito.never()).validateLoggedInUserFilter(Mockito.any(), Mockito.any());
	}

	@Test
	public void restrictFilterValues_addsOwnerFilterWhenNoOptionalFiltersWereSent() {
		Mockito.when(searchHelper.isLoggedInUserFilterRequired()).thenReturn(true);
		FilterValueDto dto = new FilterValueDto();

		partnerHelper.restrictFilterValuesToLoggedInUser(dto, OWNER_COLUMN);

		assertEquals(1, dto.getOptionalFilters().size());
		SearchFilter ownerFilter = dto.getOptionalFilters().get(0);
		assertEquals(OWNER_COLUMN, ownerFilter.getColumnName());
		assertEquals("logged-in-user", ownerFilter.getValue());
		assertEquals("equals", ownerFilter.getType());
	}

	@Test
	public void restrictFilterValues_keepsCallerFiltersAndAddsOwnerFilter() {
		Mockito.when(searchHelper.isLoggedInUserFilterRequired()).thenReturn(true);
		SearchFilter callerFilter = new SearchFilter();
		callerFilter.setColumnName("make");
		callerFilter.setValue("acme");
		callerFilter.setType("equals");
		List<SearchFilter> filters = new ArrayList<>();
		filters.add(callerFilter);
		FilterValueDto dto = new FilterValueDto();
		dto.setOptionalFilters(filters);

		partnerHelper.restrictFilterValuesToLoggedInUser(dto, OWNER_COLUMN);

		assertEquals(2, dto.getOptionalFilters().size());
		assertSame(callerFilter, dto.getOptionalFilters().get(0));
		assertEquals("logged-in-user", dto.getOptionalFilters().get(1).getValue());
		Mockito.verify(searchHelper).validateLoggedInUserFilter(filters, OWNER_COLUMN);
	}

	@Test(expected = RequestException.class)
	public void restrictFilterValues_rejectsCallerFilterForSomeoneElsesRecords() {
		Mockito.when(searchHelper.isLoggedInUserFilterRequired()).thenReturn(true);
		Mockito.doThrow(new RequestException("PMS_COM_000", "not authorized"))
				.when(searchHelper).validateLoggedInUserFilter(Mockito.any(), Mockito.eq(OWNER_COLUMN));
		SearchFilter othersFilter = new SearchFilter();
		othersFilter.setColumnName(OWNER_COLUMN);
		othersFilter.setValue("someone-else");
		othersFilter.setType("equals");
		List<SearchFilter> filters = new ArrayList<>();
		filters.add(othersFilter);
		FilterValueDto dto = new FilterValueDto();
		dto.setOptionalFilters(filters);

		partnerHelper.restrictFilterValuesToLoggedInUser(dto, OWNER_COLUMN);
	}
}
