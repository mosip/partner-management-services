/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * @author Nagarjuna Kuchi
 *
 */
@Configuration
@ConfigurationProperties(prefix = "openapi")
@Data
public class OpenApiProperties {
	private InfoProperty info;
	private PartnerManagementService partnerManagementService;
	/** Servers of the policy API group (merged from policy-management-service). */
	private PolicyManagementService policyManagementService;
}

/**
 * @author Nagarjuna Kuchi
 *
 */
@Data
class InfoProperty {
	private String title;
	private String description;
	private String version;
	private LicenseProperty license;
}

/**
 * @author Nagarjuna Kuchi
 *
 */
@Data
class LicenseProperty {
	private String name;
	private String url;
}

/**
 * @author Nagarjuna Kuchi
 *
 */
@Data
class PartnerManagementService {
	private List<Server> servers;
}

/**
 * Server list of the policy management API group, bound from
 * {@code openapi.policyManagementService.servers}.
 */
@Data
class PolicyManagementService {
	private List<Server> servers;
	/** Title and description of the policy group ({@code openapi.policyManagementService.info.*}). */
	private InfoProperty info;
}

/**
 * @author Nagarjuna Kuchi
 *
 */
@Data
class Server {
	private String description;
	private String url;
}
