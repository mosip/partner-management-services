/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.config;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import io.mosip.pms.common.util.Jackson2RestTemplateSupport;
import io.mosip.pms.partner.keycloak.service.RestInterceptor;

@Configuration
public class KeycloakRestTemplateConfig {

	@Autowired
	private RestInterceptor restInterceptor;
	
	@Bean(name = "keycloakRestTemplate")
	public RestTemplate getRestTemplate() {
		RestTemplate restTemplate = Jackson2RestTemplateSupport.useJackson2(new RestTemplate());
		restTemplate.setInterceptors(Collections.singletonList(restInterceptor));
		return restTemplate;
	}
}
