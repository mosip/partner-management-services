/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.util.List;
import java.util.Properties;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.metamodel.EntityType;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.util.AopTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import io.mosip.pms.service.PartnerManagementService;
import io.mosip.pms.test.PartnerManagementServiceTest;

/**
 * Context checks for the Spring Boot 4 upgrade (MOSIP-45835): the batch job
 * repository is database backed and the JPA metamodel holds no kernel entity.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PartnerManagementServiceTest.class)
public class BootUpgradeContextTest {

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Autowired
	private RequestMappingHandlerAdapter handlerAdapter;

	@Test
	public void jobRepositoryIsNotResourceless() {
		assertNotNull(jobRepository);
		Object target = AopTestUtils.getUltimateTargetObject(jobRepository);
		assertFalse(target instanceof ResourcelessJobRepository);
	}

	@Test
	public void jpaMetamodelHasNoKernelEntity() {
		assertFalse(entityManagerFactory.getMetamodel().getEntities().isEmpty());
		for (EntityType<?> entity : entityManagerFactory.getMetamodel().getEntities()) {
			String name = entity.getJavaType().getName();
			assertFalse("kernel entity in PMS metamodel: " + name, name.startsWith("io.mosip.kernel"));
			assertTrue(name.startsWith("io.mosip.pms"));
		}
	}

	@Test
	public void mvcJsonConverterIsJackson2() {
		List<HttpMessageConverter<?>> converters = handlerAdapter.getMessageConverters();
		boolean jackson2 = converters.stream().anyMatch(c -> c instanceof MappingJackson2HttpMessageConverter);
		assertTrue("MVC converters: " + converters, jackson2);
		assertFalse(converters.stream().anyMatch(c -> c.getClass().getSimpleName().equals("JacksonJsonHttpMessageConverter")));
	}

	@Test
	public void productionBootstrapPinsJackson2() throws Exception {
		Properties props = new Properties();
		try (InputStream in = new ClassPathResource("bootstrap.properties").getInputStream()) {
			props.load(in);
		}
		assertEquals("jackson2", props.getProperty("spring.http.converters.preferred-json-mapper"));
	}

	@Test
	public void mainClassDoesNotEnableBatchProcessing() {
		assertFalse(PartnerManagementService.class.isAnnotationPresent(EnableBatchProcessing.class));
	}
}
