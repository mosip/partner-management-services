/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.config;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import jakarta.servlet.ServletRequest;

import org.junit.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;

/**
 * Unit tests of the partner {@link ReqResFilter} in the merged service
 * (MOSIP-45834, AC5): partner requests are still wrapped, policy requests are
 * passed on unchanged as before the merge.
 */
public class ReqResFilterTest {

	private final ReqResFilter filter = new ReqResFilter();

	private ServletRequest filter(MockHttpServletRequest request) throws Exception {
		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(request, new MockHttpServletResponse(), chain);
		return chain.getRequest();
	}

	@Test
	public void partnerRequestIsWrapped() throws Exception {
		ServletRequest passed = filter(new MockHttpServletRequest("POST", "/v1/partnermanager/partners"));
		assertTrue(passed instanceof ContentCachingRequestWrapper);
	}

	@Test
	public void policyRequestIsPassedOnUnchanged() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/policymanager/policies/group/new");
		assertSame(request, filter(request));
		MockHttpServletRequest root = new MockHttpServletRequest("GET", "/v1/policymanager");
		assertSame(root, filter(root));
	}

	@Test
	public void lookalikePrefixIsStillWrapped() throws Exception {
		ServletRequest passed = filter(new MockHttpServletRequest("GET", "/v1/policymanagerx/policies"));
		assertTrue(passed instanceof ContentCachingRequestWrapper);
	}

	@Test
	public void policyPrefixIsMatchedInsideServletContext() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/app/v1/policymanager/policies");
		request.setContextPath("/app");
		assertSame(request, filter(request));
	}

	@Test
	public void streamRequestIsPassedOnUnchanged() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/partnermanager/events.stream");
		assertSame(request, filter(request));
	}

	@Test
	public void policyRequestWithRepeatedSlashIsPassedOnUnchanged() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "//v1/policymanager/policies/group/new");
		assertSame(request, filter(request));
	}

	@Test
	public void policyRequestWithPathParameterIsPassedOnUnchanged() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/policymanager;jsessionid=x/policies");
		assertSame(request, filter(request));
	}

	@Test
	public void encodedPolicyPrefixIsPassedOnUnchanged() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/%70olicymanager/policies");
		assertSame(request, filter(request));
	}
}
