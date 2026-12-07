/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.util;

import java.util.List;

import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

/**
 * Keeps Jackson 2 as the JSON library of RestTemplates built by PMS. Spring
 * Framework 7 picks the Jackson 3 converter for a new RestTemplate when
 * Jackson 3 is on the classpath; PMS DTOs and kernel classes use Jackson 2
 * annotations, so the Jackson 3 JSON converter is replaced in place.
 * See ADR-2 of MOSIP-45835.
 * <p>
 * The converter is built with Spring's default Jackson 2 mapper
 * ({@code new MappingJackson2HttpMessageConverter()}), the same mapper a plain
 * {@code new RestTemplate()} used at the base. The outbound wire format must
 * match the base: keymanager and other services expect LocalDateTime as arrays,
 * whereas the Boot ObjectMapper bean writes ISO strings.
 */
public final class Jackson2RestTemplateSupport {

	private static final String JACKSON3_JSON_CONVERTER = "org.springframework.http.converter.json.JacksonJsonHttpMessageConverter";

	private Jackson2RestTemplateSupport() {
	}

	/**
	 * Replaces each Jackson 3 JSON converter of the template (same index) with a
	 * {@link MappingJackson2HttpMessageConverter} with Spring's default mapper; adds
	 * one when the template has none.
	 *
	 * @param restTemplate the template to change
	 * @return the same template
	 */
	@SuppressWarnings("removal")
	public static RestTemplate useJackson2(RestTemplate restTemplate) {
		List<HttpMessageConverter<?>> converters = restTemplate.getMessageConverters();
		boolean replaced = false;
		for (int i = 0; i < converters.size(); i++) {
			if (JACKSON3_JSON_CONVERTER.equals(converters.get(i).getClass().getName())) {
				converters.set(i, new MappingJackson2HttpMessageConverter());
				replaced = true;
			}
		}
		if (!replaced && converters.stream().noneMatch(MappingJackson2HttpMessageConverter.class::isInstance)) {
			converters.add(new MappingJackson2HttpMessageConverter());
		}
		restTemplate.setMessageConverters(converters);
		return restTemplate;
	}
}
