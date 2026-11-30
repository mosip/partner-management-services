/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.env.Environment;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import io.mosip.pms.policy.controller.PolicyManagementController;
import io.mosip.pms.test.PartnerManagementServiceTest;

/**
 * Handler-mapping inventory of the merged partner management service
 * (MOSIP-45834, AC3 and AC8).
 * <p>
 * The live MOSIP handler mappings must equal the fixed pre-merge inventory
 * {@code pre-merge-endpoints.txt} (old servlet context path + controller
 * mapping at bbf16780), and only springdoc and {@code BasicErrorController}
 * handlers may be outside the two API prefixes.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PartnerManagementServiceTest.class)
@AutoConfigureMockMvc
public class MergedServiceHandlerMappingTest {

	private static final String PARTNER_PREFIX = "/v1/partnermanager";

	private static final String POLICY_PREFIX = "/v1/policymanager";

	@Autowired
	@Qualifier("requestMappingHandlerMapping")
	private RequestMappingHandlerMapping liveMapping;

	@Autowired
	private Environment environment;

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void everyEndpointKeepsItsPreMergeUrl() throws Exception {
		Set<String> preMerge = new TreeSet<>();
		try (InputStream in = new ClassPathResource("pre-merge-endpoints.txt").getInputStream()) {
			for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
				if (!line.isBlank() && !line.startsWith("#")) {
					preMerge.add(line.trim());
				}
			}
		}
		Set<String> live = new TreeSet<>();
		liveMapping.getHandlerMethods().forEach((info, handler) -> {
			if (handler.getBeanType().getPackageName().startsWith("io.mosip.")) {
				live.addAll(endpoints(info));
			}
		});
		assertEquals(148, preMerge.size());
		assertEquals(preMerge, live);
	}

	@Test
	public void onlyFrameworkHandlersAreUnprefixed() {
		liveMapping.getHandlerMethods().forEach((info, handler) -> {
			String type = handler.getBeanType().getName();
			if (type.startsWith("org.springdoc.") || type.equals(BasicErrorController.class.getName())) {
				return;
			}
			for (String pattern : info.getPatternValues()) {
				assertTrue(type + " " + pattern,
						pattern.startsWith(PARTNER_PREFIX + "/") || pattern.startsWith(POLICY_PREFIX + "/"));
			}
		});
	}

	@Test
	public void policyEndpointsAreServedUnderPolicyPrefix() throws Exception {
		Set<String> policyPatterns = new TreeSet<>();
		liveMapping.getHandlerMethods().forEach((info, handler) -> {
			if (handler.getBeanType().equals(PolicyManagementController.class)) {
				policyPatterns.addAll(info.getPatternValues());
			}
		});
		assertTrue(policyPatterns.contains("/v1/policymanager/policies/group/new"));
		assertTrue(policyPatterns.contains("/v1/policymanager/policies/{policyId}"));
		assertTrue(policyPatterns.contains("/v1/policymanager/policies/active/group/{groupName}"));
		for (String pattern : policyPatterns) {
			assertTrue(pattern, pattern.startsWith("/v1/policymanager/policies"));
		}
	}

	@Test
	public void actuatorIsServedUnderPartnerPrefixOnly() throws Exception {
		assertEquals("/v1/partnermanager/actuator", environment.getProperty("management.endpoints.web.base-path"));
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/actuator/health"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void swaggerListsPartnerAndPolicyGroupsUnderPartnerPrefix() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/v3/api-docs/swagger-config"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.urls[*].name", Matchers.hasItems("partner", "policy")))
				.andExpect(jsonPath("$.urls[*].url", Matchers.hasItems(
						"/v1/partnermanager/v3/api-docs/partner", "/v1/partnermanager/v3/api-docs/policy")));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/v3/api-docs/policy"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/v1/policymanager/policies/group/new']").exists())
				.andExpect(jsonPath("$.paths['/v1/partnermanager/partners/{partnerId}']").doesNotExist())
				.andExpect(jsonPath("$.servers[0].url").value("https://localhost"))
				.andExpect(jsonPath("$.info.title").value("Policy Manager Services API documentation"))
				.andExpect(jsonPath("$.info.description").value("Policy Manager Services API documentation"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/v3/api-docs/partner"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/v1/partnermanager/partners/{partnerId}']").exists())
				.andExpect(jsonPath("$.paths['/v1/policymanager/policies/group/new']").doesNotExist())
				.andExpect(jsonPath("$.info.title").value("Partner Management Services API documentation"))
				.andExpect(content().string(Matchers.not(Matchers.containsString("/v1/partnermanager/v1/"))));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());
	}

	private static Set<String> endpoints(RequestMappingInfo info) {
		Set<String> methods = new TreeSet<>();
		info.getMethodsCondition().getMethods().forEach(method -> methods.add(method.name()));
		String httpMethods = methods.isEmpty() ? "ANY" : String.join(",", methods);
		Set<String> result = new TreeSet<>();
		info.getPatternValues().forEach(pattern -> result.add(httpMethods + " " + pattern));
		return result;
	}
}
