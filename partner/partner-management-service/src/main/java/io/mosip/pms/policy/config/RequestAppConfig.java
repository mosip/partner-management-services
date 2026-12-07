/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.policy.config;

import jakarta.servlet.Filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.mosip.pms.config.PmsApiPathConfig;

/**
 * Config class with beans for key manager service and request logging
 * <p>
 * The policy {@link ReqResFilter} logs the request body, so in the merged partner management service it is
 * registered only for the policy URLs. It is deliberately not exposed as a {@link Filter} bean: Spring Boot
 * would register such a bean a second time on every URL.
 * 
 * @author Nagarjuna Kuchi
 * @since 1.0.0
 *
 */
@Configuration
public class RequestAppConfig {	
	
	@Value("${mosip.pms.policy.path-prefix:" + PmsApiPathConfig.DEFAULT_POLICY_PATH_PREFIX + "}")
	private String policyPathPrefix;

	@Bean
	public FilterRegistrationBean<Filter> registerReqResFilter() {
		
		FilterRegistrationBean<Filter> corsBean = new FilterRegistrationBean<>();
		
		corsBean.setFilter(new ReqResFilter());
		corsBean.addUrlPatterns(policyPathPrefix + "/*");
		corsBean.setOrder(1);
		
		return corsBean;
	}
}
