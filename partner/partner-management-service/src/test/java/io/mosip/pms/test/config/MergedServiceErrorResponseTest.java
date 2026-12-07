/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.method.ControllerAdviceBean;
import org.springframework.web.servlet.mvc.method.annotation.ExceptionHandlerExceptionResolver;

import io.mosip.kernel.authcodeflowproxy.api.exception.AuthCodeProxyExceptionHandler;

import io.mosip.pms.common.constant.ValidationErrorCode;
import io.mosip.pms.common.util.RequestValidator;
import io.mosip.pms.partner.exception.PartnerServiceException;
import io.mosip.pms.partner.service.PartnerService;
import io.mosip.pms.policy.dto.PolicyWithAuthPolicyDto;
import io.mosip.pms.policy.errorMessages.ApiExceptionHandler;
import io.mosip.pms.policy.errorMessages.ErrorMessages;
import io.mosip.pms.policy.errorMessages.PolicyManagementServiceException;
import io.mosip.pms.policy.service.PolicyManagementService;
import io.mosip.pms.policy.util.AuditUtil;
import io.mosip.pms.service.PartnerManagementService;
import io.mosip.pms.test.PartnerManagementServiceTest;

/**
 * Error bodies and role checks of the merged partner management service
 * (MOSIP-45834, AC4 and AC5, design amendment A2): policy APIs keep the policy
 * {@code ApiExceptionHandler} body, partner APIs keep the
 * {@code PartnerServiceResponseExceptionHandler} body, and 405/415 keep the
 * Spring default problem body on both prefixes.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PartnerManagementServiceTest.class)
@AutoConfigureMockMvc
@TestPropertySource(properties = { "mosip.role.pms.getpoliciesgrouppolicygroupid=POLICYMANAGER,PARTNER_ADMIN",
		"mosip.role.pms.getpartnerspartnerid=PARTNER_ADMIN",
		"mosip.role.pms.postpoliciesgroupnew=POLICYMANAGER,PARTNER_ADMIN",
		"mosip.role.pms.getpoliciesgroupall=POLICYMANAGER,PARTNER_ADMIN" })
public class MergedServiceErrorResponseTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PolicyManagementService policyManagementService;

	@MockitoBean
	private PartnerService partnerService;

	@MockitoBean
	private AuditUtil policyAuditUtil;

	@MockitoBean
	private RequestValidator requestValidator;

	@Autowired
	private ObjectMapper objectMapper;

	/**
	 * Before the merge only the policy request filter ran on policy requests; it passes its own request wrapper
	 * (not a ContentCachingRequestWrapper), so the policy handler left id and version empty even when the request
	 * body carried them. The partner request filter must not change that.
	 */
	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void policyErrorBodyKeepsPreMergeIdAndVersion() throws Exception {
		Mockito.when(policyManagementService.createPolicyGroup(Mockito.any()))
				.thenThrow(new PolicyManagementServiceException("PMS_POL_TEST", "policy group exists"));
		String body = "{\"id\":\"mosip.partnermanagement.policy.group.create\",\"version\":\"1.0\","
				+ "\"requesttime\":\"2026-11-27T10:00:00.000Z\",\"request\":{\"name\":\"group1\",\"desc\":\"group one\"}}";

		String response = mockMvc.perform(MockMvcRequestBuilders.post("/v1/policymanager/policies/group/new")
				.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_POL_TEST"))
				.andReturn().getResponse().getContentAsString();

		JsonNode json = objectMapper.readTree(response);
		assertTrue(response, json.path("id").isNull() || json.path("id").isMissingNode());
		assertTrue(response, json.path("version").isNull() || json.path("version").isMissingNode());
		assertEquals(1, json.path("errors").size());
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void policyExceptionGetsPolicyHandlerBody() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroupPolicy("pg-1"))
				.thenThrow(new PolicyManagementServiceException("PMS_POL_TEST", "policy group not found"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_POL_TEST"))
				.andExpect(jsonPath("$.errors[0].message").value("policy group not found"));
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void unexpectedPolicyErrorGetsPolicyDefaultCode() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroupPolicy("pg-2"))
				.thenThrow(new IllegalStateException("boom"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode")
						.value(ErrorMessages.INTERNAL_SERVER_ERROR.getErrorCode()))
				.andExpect(jsonPath("$.errors[0].message")
						.value(ErrorMessages.INTERNAL_SERVER_ERROR.getErrorMessage()));
	}

	/**
	 * The kernel AuthCodeProxyExceptionHandler (also HIGHEST_PRECEDENCE, unscoped) handles
	 * AuthenticationServiceException; on policy endpoints the policy handler must still answer.
	 */
	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void authenticationServiceExceptionOnPolicyEndpointGetsPolicyBody() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroupPolicy("pg-4"))
				.thenThrow(new AuthenticationServiceException("token rejected"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode")
						.value(ErrorMessages.INTERNAL_SERVER_ERROR.getErrorCode()));
	}

	/**
	 * Both the policy ApiExceptionHandler and the kernel AuthCodeProxyExceptionHandler are HIGHEST_PRECEDENCE, so
	 * the resolver keeps their registration order, which is the order of the base packages in the real main class
	 * {@code @ComponentScan}. Scans those packages in that order (limited to the two advice types) and asserts the
	 * policy advice is consulted first.
	 */
	@Test
	public void policyAdviceIsOrderedBeforeKernelAuthCodeProxyAdviceWithMainClassScan() throws Exception {
		assertEquals(Ordered.HIGHEST_PRECEDENCE, ApiExceptionHandler.class.getAnnotation(Order.class).value());
		assertEquals(Ordered.HIGHEST_PRECEDENCE,
				AuthCodeProxyExceptionHandler.class.getAnnotation(Order.class).value());

		try (GenericApplicationContext context = new GenericApplicationContext()) {
			context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("adapter", Collections
					.singletonMap("mosip.auth.adapter.impl.basepackage", "io.mosip.kernel.auth.defaultadapter")));
			ClassPathBeanDefinitionScanner scanner = new ClassPathBeanDefinitionScanner(context, false);
			scanner.addIncludeFilter(new AssignableTypeFilter(ApiExceptionHandler.class));
			scanner.addIncludeFilter(new AssignableTypeFilter(AuthCodeProxyExceptionHandler.class));
			List<String> basePackages = new ArrayList<>();
			for (String basePackage : PartnerManagementService.class.getAnnotation(ComponentScan.class).basePackages()) {
				basePackages.add(context.getEnvironment().resolveRequiredPlaceholders(basePackage));
			}
			scanner.scan(basePackages.toArray(new String[0]));
			context.registerBean(ObjectMapper.class);
			context.refresh();

			ExceptionHandlerExceptionResolver resolver = new ExceptionHandlerExceptionResolver();
			resolver.setApplicationContext(context);
			resolver.afterPropertiesSet();
			List<Class<?>> adviceOrder = new ArrayList<>();
			for (ControllerAdviceBean advice : resolver.getExceptionHandlerAdviceCache().keySet()) {
				adviceOrder.add(advice.getBeanType());
			}
			int policyIndex = adviceOrder.indexOf(ApiExceptionHandler.class);
			int kernelIndex = adviceOrder.indexOf(AuthCodeProxyExceptionHandler.class);
			assertTrue(adviceOrder.toString(), policyIndex >= 0 && kernelIndex >= 0);
			assertTrue(Arrays.toString(adviceOrder.toArray()), policyIndex < kernelIndex);
		}
	}

	/** Policy input keeps the pre-merge policy regex: a backslash is rejected. */
	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void policyInputWithBackslashIsRejectedAsBeforeMerge() throws Exception {
		String body = "{\"id\":\"mosip.partnermanagement.policy.group.create\",\"version\":\"1.0\","
				+ "\"requesttime\":\"2026-11-27T10:00:00.000Z\",\"request\":{\"name\":\"group\\\\1\",\"desc\":\"group one\"}}";

		mockMvc.perform(MockMvcRequestBuilders.post("/v1/policymanager/policies/group/new").with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value(ValidationErrorCode.INVALID_INPUT_VALUE.getErrorCode()));
		Mockito.verifyNoInteractions(policyManagementService);
	}

	@Test
	@WithMockUser(roles = { "PARTNER" })
	public void policyRoleCheckReturns403WithKernelBody() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-3"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].errorCode").value("KER-ATH-403"))
				.andExpect(jsonPath("$.errors[0].message").value("Forbidden"))
				.andExpect(jsonPath("$.responsetime").exists())
				.andExpect(jsonPath("$.responsetime").isNotEmpty());
		Mockito.verifyNoInteractions(policyManagementService);
	}

	@Test
	@WithMockUser(roles = { "PARTNER" })
	public void policyGroupAllWithWrongRoleReturns403WithKernelBody() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/all"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].errorCode").value("KER-ATH-403"))
				.andExpect(jsonPath("$.errors[0].message").value("Forbidden"))
				.andExpect(jsonPath("$.responsetime").exists())
				.andExpect(jsonPath("$.responsetime").isNotEmpty());
		Mockito.verifyNoInteractions(policyManagementService);
	}

	@Test
	@WithMockUser(roles = { "PARTNER" })
	public void policyGroupNewWithWrongRoleReturns403WithKernelBody() throws Exception {
		String body = "{\"id\":\"mosip.partnermanagement.policy.group.create\",\"version\":\"1.0\","
				+ "\"requesttime\":\"2026-11-27T10:00:00.000Z\",\"request\":{\"name\":\"group1\",\"desc\":\"group one\"}}";

		mockMvc.perform(MockMvcRequestBuilders.post("/v1/policymanager/policies/group/new").with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].errorCode").value("KER-ATH-403"))
				.andExpect(jsonPath("$.errors[0].message").value("Forbidden"))
				.andExpect(jsonPath("$.responsetime").exists())
				.andExpect(jsonPath("$.responsetime").isNotEmpty());
		Mockito.verifyNoInteractions(policyManagementService);
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void accessDeniedFromServiceOnPolicyEndpointReturns403WithKernelBody() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroupPolicy("pg-5"))
				.thenThrow(new AccessDeniedException("denied"));

		String response = mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-5"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].errorCode").value("KER-ATH-403"))
				.andExpect(jsonPath("$.errors[0].message").value("Forbidden"))
				.andExpect(jsonPath("$.responsetime").exists())
				.andExpect(jsonPath("$.responsetime").isNotEmpty())
				.andReturn().getResponse().getContentAsString();
		assertFalse(response, response.contains("denied"));
		Mockito.verify(policyManagementService).getPolicyGroupPolicy("pg-5");
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void policyGroupByIdWithPolicyManagerRoleStillReturns200() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroupPolicy("pg-6"))
				.thenReturn(new PolicyWithAuthPolicyDto());

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/pg-6"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors").isEmpty());
		Mockito.verify(policyManagementService, Mockito.times(1)).getPolicyGroupPolicy("pg-6");
	}

	@Test
	@WithMockUser(roles = { "PARTNER", "POLICYMANAGER" })
	public void policyGroupAllWithMixedRolesReturns200() throws Exception {
		Mockito.when(policyManagementService.getPolicyGroup()).thenReturn(Collections.emptyList());

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/policies/group/all"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors").isEmpty());
		Mockito.verify(policyManagementService, Mockito.times(1)).getPolicyGroup();
	}

	@Test
	@WithMockUser(roles = { "PARTNER_ADMIN" })
	public void partnerExceptionGetsPartnerHandlerBody() throws Exception {
		Mockito.when(partnerService.getPartnerDetails("p-1"))
				.thenThrow(new PartnerServiceException("PMS_PRT_TEST", "partner not found"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/p-1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_TEST"))
				.andExpect(jsonPath("$.errors[0].message").value("partner not found"));
	}

	@Test
	@WithMockUser(roles = { "PARTNER_ADMIN" })
	public void unexpectedPartnerErrorGetsPartnerDefaultBody() throws Exception {
		Mockito.when(partnerService.getPartnerDetails("p-2")).thenThrow(new IllegalStateException("boom"));

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/p-2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").doesNotExist())
				.andExpect(jsonPath("$.errors[0].message").value("boom"));
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void methodNotAllowedOnPolicyPrefix() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.delete("/v1/policymanager/policies/group/all").with(csrf()))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.status").value(405));
	}

	@Test
	@WithMockUser(roles = { "PARTNER_ADMIN" })
	public void methodNotAllowedOnPartnerPrefix() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.delete("/v1/partnermanager/notifications").with(csrf()))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.status").value(405));
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void unsupportedMediaTypeOnPolicyPrefix() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.post("/v1/policymanager/policies/group/new").with(csrf())
				.contentType(MediaType.TEXT_PLAIN).content("not json"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.status").value(415));
		Mockito.verifyNoInteractions(policyManagementService);
	}

	@Test
	@WithMockUser(roles = { "PARTNER_ADMIN" })
	public void unsupportedMediaTypeOnPartnerPrefix() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.post("/v1/partnermanager/partners/v2").with(csrf())
				.contentType(MediaType.TEXT_PLAIN).content("not json"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.status").value(415));
		Mockito.verifyNoInteractions(partnerService);
	}

	@Test
	@WithMockUser(roles = { "POLICYMANAGER" })
	public void unknownUrlUnderEitherPrefixIsNotFound() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/policymanager/partners/p-1"))
				.andExpect(status().isNotFound());
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/policies/group/all"))
				.andExpect(status().isNotFound());
	}
}
