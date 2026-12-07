/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.config;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.UrlPathHelper;


/**
 * @author sanjeev.shrivastava
 *
 * <p>Policy API requests (under {@code mosip.pms.policy.path-prefix}) are passed on unchanged: they have their
 * own request filter ({@code io.mosip.pms.policy.config.ReqResFilter}), and the policy error handler must not
 * see a {@link ContentCachingRequestWrapper}, exactly as before policy-management-service was merged into this
 * service.</p>
 */
@Component
public class ReqResFilter implements Filter {

	@Value("${mosip.pms.policy.path-prefix:" + PmsApiPathConfig.DEFAULT_POLICY_PATH_PREFIX + "}")
	private String policyPathPrefix = PmsApiPathConfig.DEFAULT_POLICY_PATH_PREFIX;

	private static final UrlPathHelper URL_PATH_HELPER = new UrlPathHelper();

	/*
	 * (non-Javadoc)
	 * 
	 * @see jakarta.servlet.Filter#init(jakarta.servlet.FilterConfig)
	 */
	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		// over-ridden method
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see jakarta.servlet.Filter#doFilter(jakarta.servlet.ServletRequest,
	 * jakarta.servlet.ServletResponse, jakarta.servlet.FilterChain)
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;
		ContentCachingRequestWrapper requestWrapper = null;
		ContentCachingResponseWrapper responseWrapper = null;
		
			// Default processing for url ends with .stream, and for the policy APIs
			if (httpServletRequest.getRequestURI().endsWith(".stream") || isPolicyRequest(httpServletRequest)) {
				chain.doFilter(request, response);
				return;
			}
			requestWrapper = new ContentCachingRequestWrapper(httpServletRequest, 0);
			responseWrapper = new ContentCachingResponseWrapper(httpServletResponse);
			chain.doFilter(requestWrapper, responseWrapper);
			responseWrapper.copyBodyToResponse();

	}

	/**
	 * Tells whether a request targets the policy APIs.
	 *
	 * <p>Uses the decoded path within the servlet context with {@code ;} parameters removed and repeated slashes
	 * collapsed, which is the path the servlet container matches the policy filter's URL pattern against, so a
	 * request such as {@code //v1/policymanager/...} or {@code /v1/policymanager;x=1/...} goes to exactly one of
	 * the two filters.</p>
	 *
	 * @param request the request
	 * @return true if the path inside the servlet context is the policy prefix or below it
	 */
	boolean isPolicyRequest(HttpServletRequest request) {
		String path = URL_PATH_HELPER.getPathWithinApplication(request);
		return path.equals(policyPathPrefix) || path.startsWith(policyPathPrefix + "/");
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see jakarta.servlet.Filter#destroy()
	 */
	@Override
	public void destroy() {
		// over-ridden method
	}
}
