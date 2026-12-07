/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves the partner and policy APIs of the merged partner management service
 * from one servlet context (root) while keeping their historical URLs.
 * <p>
 * The prefix is chosen from the package of the controller (an include list, so
 * that framework controllers such as springdoc, actuator and
 * {@code BasicErrorController} are never prefixed):
 * <ul>
 * <li>{@value #POLICY_PACKAGE}.. &rarr; policy prefix (default
 * {@value #DEFAULT_POLICY_PATH_PREFIX})</li>
 * <li>{@value #PMS_PACKAGE}.. except the policy package, and
 * {@value #AUTH_CODE_FLOW_PROXY_PACKAGE}.. &rarr; partner prefix (default
 * {@value #DEFAULT_PARTNER_PATH_PREFIX})</li>
 * </ul>
 */
@Configuration
public class PmsApiPathConfig implements WebMvcConfigurer {

	/** Root package of all PMS controllers. */
	public static final String PMS_PACKAGE = "io.mosip.pms";

	/** Package of the policy management controllers. */
	public static final String POLICY_PACKAGE = "io.mosip.pms.policy";

	/** Package of the kernel login/logout controllers (auth code flow proxy). */
	public static final String AUTH_CODE_FLOW_PROXY_PACKAGE = "io.mosip.kernel.authcodeflowproxy";

	/** Default URL prefix of the partner management APIs. */
	public static final String DEFAULT_PARTNER_PATH_PREFIX = "/v1/partnermanager";

	/** Default URL prefix of the policy management APIs. */
	public static final String DEFAULT_POLICY_PATH_PREFIX = "/v1/policymanager";

	private final String partnerPathPrefix;

	private final String policyPathPrefix;

	/**
	 * Creates the path configuration.
	 *
	 * @param partnerPathPrefix URL prefix of the partner APIs
	 *                          ({@code mosip.pms.partner.path-prefix})
	 * @param policyPathPrefix  URL prefix of the policy APIs
	 *                          ({@code mosip.pms.policy.path-prefix})
	 */
	public PmsApiPathConfig(
			@Value("${mosip.pms.partner.path-prefix:" + DEFAULT_PARTNER_PATH_PREFIX + "}") String partnerPathPrefix,
			@Value("${mosip.pms.policy.path-prefix:" + DEFAULT_POLICY_PATH_PREFIX + "}") String policyPathPrefix) {
		this.partnerPathPrefix = partnerPathPrefix;
		this.policyPathPrefix = policyPathPrefix;
	}

	/**
	 * Registers the policy and partner URL prefixes for the matching controllers.
	 *
	 * @param configurer the path match configurer
	 */
	@Override
	public void configurePathMatch(PathMatchConfigurer configurer) {
		configurer.addPathPrefix(policyPathPrefix, PmsApiPathConfig::isPolicyController);
		configurer.addPathPrefix(partnerPathPrefix, PmsApiPathConfig::isPartnerController);
	}

	/**
	 * @return the URL prefix of the partner APIs
	 */
	public String getPartnerPathPrefix() {
		return partnerPathPrefix;
	}

	/**
	 * @return the URL prefix of the policy APIs
	 */
	public String getPolicyPathPrefix() {
		return policyPathPrefix;
	}

	/**
	 * Tells whether a controller belongs to the policy management APIs.
	 *
	 * @param controllerType the controller class
	 * @return true if the class is in {@value #POLICY_PACKAGE} or a sub-package
	 */
	public static boolean isPolicyController(Class<?> controllerType) {
		return isInPackage(controllerType, POLICY_PACKAGE);
	}

	/**
	 * Tells whether a controller belongs to the partner management APIs.
	 *
	 * @param controllerType the controller class
	 * @return true if the class is a PMS controller outside the policy package, or
	 *         a kernel auth code flow proxy controller
	 */
	public static boolean isPartnerController(Class<?> controllerType) {
		return (isInPackage(controllerType, PMS_PACKAGE) && !isPolicyController(controllerType))
				|| isInPackage(controllerType, AUTH_CODE_FLOW_PROXY_PACKAGE);
	}

	/**
	 * Tells whether a class is in a package or one of its sub-packages.
	 *
	 * @param type        the class
	 * @param packageName the package name
	 * @return true if the class's package is {@code packageName} or starts with
	 *         {@code packageName + "."}
	 */
	static boolean isInPackage(Class<?> type, String packageName) {
		String typePackage = type.getPackageName();
		return typePackage.equals(packageName) || typePackage.startsWith(packageName + ".");
	}
}
