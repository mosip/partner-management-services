/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import io.mosip.pms.partner.keycloak.service.RestInterceptor;

/**
 * The PMS-built RestTemplates carry exactly one JSON converter: the Jackson 2
 * one with Spring's default mapper (MOSIP-45835).
 */
@SuppressWarnings("removal")
public class RestTemplateConvertersConfigTest {

	/** Outbound wire format must match the base: LocalDateTime as an array, not an ISO string. */
	private void assertLocalDateTimeWrittenAsArray(MappingJackson2HttpMessageConverter converter) {
		try {
			ByteArrayOutputStream body = new ByteArrayOutputStream();
			HttpHeaders headers = new HttpHeaders();
			HttpOutputMessage message = new HttpOutputMessage() {
				@Override
				public OutputStream getBody() {
					return body;
				}

				@Override
				public HttpHeaders getHeaders() {
					return headers;
				}
			};
			converter.write(Map.of("timeStamp", LocalDateTime.of(2026, 12, 7, 14, 19, 5, 266593800)),
					MediaType.APPLICATION_JSON, message);
			assertEquals("{\"timeStamp\":[2026,12,7,14,19,5,266593800]}", body.toString(StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private void assertSingleJackson2JsonConverter(RestTemplate template) {
		List<HttpMessageConverter<?>> json = template.getMessageConverters().stream()
				.filter(c -> c.canWrite(Map.class, MediaType.APPLICATION_JSON)).toList();
		assertEquals(1, json.size());
		assertTrue(json.get(0) instanceof MappingJackson2HttpMessageConverter);
		assertLocalDateTimeWrittenAsArray((MappingJackson2HttpMessageConverter) json.get(0));
		for (HttpMessageConverter<?> c : template.getMessageConverters()) {
			assertFalse(c.getClass().getName().startsWith("tools.jackson"));
		}
	}

	@Test
	public void authRestTemplateUsesJackson2Converter() {
		assertSingleJackson2JsonConverter(new AuthRestTemplateConfig().restTemplate());
	}

	@Test
	public void keycloakRestTemplateUsesJackson2ConverterAndKeepsInterceptor() {
		KeycloakRestTemplateConfig config = new KeycloakRestTemplateConfig();
		RestInterceptor interceptor = Mockito.mock(RestInterceptor.class);
		ReflectionTestUtils.setField(config, "restInterceptor", interceptor);
		RestTemplate template = config.getRestTemplate();
		assertSingleJackson2JsonConverter(template);
		assertEquals(List.of(interceptor), template.getInterceptors());
	}
}
