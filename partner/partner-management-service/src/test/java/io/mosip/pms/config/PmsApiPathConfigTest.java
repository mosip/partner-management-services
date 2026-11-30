/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import java.util.function.Predicate;

import org.junit.Test;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;

import io.mosip.kernel.authcodeflowproxy.api.controller.LoginController;
import io.mosip.pms.device.controller.DeviceDetailController;
import io.mosip.pms.oauth.client.controller.ClientManagementController;
import io.mosip.pms.partner.controller.PartnerServiceController;
import io.mosip.pms.policy.controller.PolicyManagementController;

/**
 * Unit tests of {@link PmsApiPathConfig}: which controllers get which API
 * prefix (MOSIP-45834, AC3, design amendment A1).
 */
public class PmsApiPathConfigTest {

	@Test
	public void policyControllerGetsOnlyPolicyPrefix() {
		assertTrue(PmsApiPathConfig.isPolicyController(PolicyManagementController.class));
		assertFalse(PmsApiPathConfig.isPartnerController(PolicyManagementController.class));
	}

	@Test
	public void partnerControllersGetOnlyPartnerPrefix() {
		for (Class<?> type : new Class<?>[] { PartnerServiceController.class, DeviceDetailController.class,
				ClientManagementController.class }) {
			assertTrue(type.getName(), PmsApiPathConfig.isPartnerController(type));
			assertFalse(type.getName(), PmsApiPathConfig.isPolicyController(type));
		}
	}

	@Test
	public void authCodeFlowProxyControllerGetsPartnerPrefix() {
		assertTrue(PmsApiPathConfig.isPartnerController(LoginController.class));
		assertFalse(PmsApiPathConfig.isPolicyController(LoginController.class));
	}

	@Test
	public void frameworkControllersAreNotPrefixed() {
		assertFalse(PmsApiPathConfig.isPartnerController(BasicErrorController.class));
		assertFalse(PmsApiPathConfig.isPolicyController(BasicErrorController.class));
		assertFalse(PmsApiPathConfig.isPartnerController(String.class));
	}

	@Test
	public void packageMatchIsOnPackageBoundary() {
		// io.mosip.pmsx is not inside io.mosip.pms; io.mosip.pms.policyx is not inside io.mosip.pms.policy
		assertFalse(PmsApiPathConfig.isInPackage(PmsApiPathConfigTest.class, "io.mosip.pm"));
		assertTrue(PmsApiPathConfig.isInPackage(PmsApiPathConfigTest.class, "io.mosip.pms.config"));
		assertTrue(PmsApiPathConfig.isInPackage(PmsApiPathConfigTest.class, "io.mosip.pms"));
		assertFalse(PmsApiPathConfig.isInPackage(PmsApiPathConfigTest.class, "io.mosip.pms.conf"));
	}

	@Test
	public void configurePathMatchRegistersBothPrefixes() {
		PmsApiPathConfig config = new PmsApiPathConfig(PmsApiPathConfig.DEFAULT_PARTNER_PATH_PREFIX,
				PmsApiPathConfig.DEFAULT_POLICY_PATH_PREFIX);
		ExposedPathMatchConfigurer configurer = new ExposedPathMatchConfigurer();
		config.configurePathMatch(configurer);

		Map<String, Predicate<Class<?>>> prefixes = configurer.prefixes();
		assertEquals(2, prefixes.size());
		assertTrue(prefixes.get("/v1/policymanager").test(PolicyManagementController.class));
		assertFalse(prefixes.get("/v1/policymanager").test(PartnerServiceController.class));
		assertTrue(prefixes.get("/v1/partnermanager").test(PartnerServiceController.class));
		assertFalse(prefixes.get("/v1/partnermanager").test(PolicyManagementController.class));
		assertEquals("/v1/partnermanager", config.getPartnerPathPrefix());
		assertEquals("/v1/policymanager", config.getPolicyPathPrefix());
	}

	/** Exposes the registered prefixes, which {@link PathMatchConfigurer} keeps protected. */
	private static class ExposedPathMatchConfigurer extends PathMatchConfigurer {
		Map<String, Predicate<Class<?>>> prefixes() {
			return getPathPrefixes();
		}
	}
}
