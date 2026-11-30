/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;

import org.junit.Test;

import io.swagger.v3.oas.models.OpenAPI;

/**
 * Unit tests of the server URL handling in {@link SwaggerConfig}
 * (MOSIP-45834, AC8, design amendment A4).
 */
public class SwaggerConfigTest {

	@Test
	public void toHostRootStripsPathQueryAndFragment() {
		assertEquals("https://api.example.org", SwaggerConfig.toHostRoot("https://api.example.org/v1/partnermanager"));
		assertEquals("http://localhost:9109", SwaggerConfig.toHostRoot("http://localhost:9109/v1/policymanager?a=b#c"));
		assertEquals("https://api.example.org", SwaggerConfig.toHostRoot("https://api.example.org"));
	}

	@Test
	public void toHostRootKeepsValuesThatAreNotAbsoluteUrls() {
		assertNull(SwaggerConfig.toHostRoot(null));
		assertEquals("", SwaggerConfig.toHostRoot(""));
		assertEquals("/v1/partnermanager", SwaggerConfig.toHostRoot("/v1/partnermanager"));
		assertEquals("http://bad host/x", SwaggerConfig.toHostRoot("http://bad host/x"));
	}

	@Test
	public void toHostRootServersMapsEveryConfiguredServer() {
		Server server = new Server();
		server.setDescription("Policy Manager Service");
		server.setUrl("https://api.example.org/v1/policymanager");

		List<io.swagger.v3.oas.models.servers.Server> servers = SwaggerConfig
				.toHostRootServers(Collections.singletonList(server));

		assertEquals(1, servers.size());
		assertEquals("https://api.example.org", servers.get(0).getUrl());
		assertEquals("Policy Manager Service", servers.get(0).getDescription());
		assertTrue(SwaggerConfig.toHostRootServers(null).isEmpty());
	}

	@Test
	public void replaceServersOnlyWhenServersAreConfigured() {
		OpenAPI api = new OpenAPI().addServersItem(new io.swagger.v3.oas.models.servers.Server().url("http://default"));
		SwaggerConfig.replaceServers(api, Collections.emptyList());
		assertEquals("http://default", api.getServers().get(0).getUrl());

		SwaggerConfig.replaceServers(api,
				Collections.singletonList(new io.swagger.v3.oas.models.servers.Server().url("https://api.example.org")));
		assertEquals(1, api.getServers().size());
		assertEquals("https://api.example.org", api.getServers().get(0).getUrl());
	}

	@Test
	public void replaceTitleGivesTheGroupItsOwnInfo() {
		io.swagger.v3.oas.models.info.Info shared = new io.swagger.v3.oas.models.info.Info()
				.title("Partner Management Services API documentation").description("partner").version("1.0");
		OpenAPI api = new OpenAPI().info(shared);
		InfoProperty policy = new InfoProperty();
		policy.setTitle("Policy Manager Services API documentation");
		policy.setDescription("Policy Manager Services API documentation");

		SwaggerConfig.replaceTitle(api, policy);

		assertEquals("Policy Manager Services API documentation", api.getInfo().getTitle());
		assertEquals("Policy Manager Services API documentation", api.getInfo().getDescription());
		assertEquals("1.0", api.getInfo().getVersion());
		// the shared info object is not changed
		assertEquals("Partner Management Services API documentation", shared.getTitle());
	}

	@Test
	public void replaceTitleKeepsSharedInfoWhenNothingConfigured() {
		io.swagger.v3.oas.models.info.Info shared = new io.swagger.v3.oas.models.info.Info().title("t");
		OpenAPI api = new OpenAPI().info(shared);
		SwaggerConfig.replaceTitle(api, null);
		SwaggerConfig.replaceTitle(api, new InfoProperty());
		assertEquals(shared, api.getInfo());
	}
}
