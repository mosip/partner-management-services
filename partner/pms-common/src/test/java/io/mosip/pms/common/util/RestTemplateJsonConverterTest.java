/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.util;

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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@SuppressWarnings("removal")
public class RestTemplateJsonConverterTest {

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
		List<HttpMessageConverter<?>> jsonConverters = template.getMessageConverters().stream()
				.filter(c -> c.canWrite(Map.class, MediaType.APPLICATION_JSON)).toList();
		assertEquals(1, jsonConverters.size());
		assertTrue(jsonConverters.get(0) instanceof MappingJackson2HttpMessageConverter);
		assertLocalDateTimeWrittenAsArray((MappingJackson2HttpMessageConverter) jsonConverters.get(0));
		for (HttpMessageConverter<?> c : template.getMessageConverters()) {
			assertFalse(c.getClass().getName().startsWith("tools.jackson"));
			assertFalse(c.getClass().getSimpleName().equals("JacksonJsonHttpMessageConverter"));
		}
	}

	@Test
	public void useJackson2ReplacesJackson3Converter() {
		RestTemplate template = new RestTemplate();
		assertSingleJackson2JsonConverter(Jackson2RestTemplateSupport.useJackson2(template));
	}

	@Test
	public void useJackson2IsIdempotent() {
		RestTemplate template = Jackson2RestTemplateSupport.useJackson2(new RestTemplate());
		int size = template.getMessageConverters().size();
		Jackson2RestTemplateSupport.useJackson2(template);
		assertEquals(size, template.getMessageConverters().size());
		assertSingleJackson2JsonConverter(template);
	}

	@Test
	public void useJackson2AddsConverterWhenNoneExists() {
		RestTemplate template = new RestTemplate(List.of(new org.springframework.http.converter.StringHttpMessageConverter()));
		assertSingleJackson2JsonConverter(Jackson2RestTemplateSupport.useJackson2(template));
	}

	@Test
	public void restUtilTemplateUsesJackson2() throws Exception {
		RestUtil restUtil = new RestUtil();
		assertSingleJackson2JsonConverter(restUtil.getRestTemplate());
	}
}
