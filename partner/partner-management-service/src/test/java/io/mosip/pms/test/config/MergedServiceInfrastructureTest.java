/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.FixedRateTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.Task;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;

import io.mosip.pms.common.constant.ValidationErrorCode;
import io.mosip.pms.common.exception.RequestException;
import io.mosip.pms.common.validator.InputValidator;

import io.mosip.pms.partner.dto.AuthorizedRolesDto;
import io.mosip.pms.policy.controller.PolicyManagementController;
import io.mosip.pms.policy.config.ReqResFilter;
import io.mosip.pms.test.PartnerManagementServiceTest;

/**
 * Bean-level checks of the merged partner management service (MOSIP-45834):
 * request-body logging scope (AC6), scheduled jobs (AC7), merged role bean and
 * renamed beans (AC4, clashes C1/C2), and the two OpenAPI groups (AC8).
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PartnerManagementServiceTest.class)
public class MergedServiceInfrastructureTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private ScheduledAnnotationBeanPostProcessor scheduledAnnotationBeanPostProcessor;

	@Test
	@SuppressWarnings("unchecked")
	public void policyRequestBodyLoggingIsLimitedToPolicyUrls() {
		FilterRegistrationBean<?> registration = applicationContext.getBean("registerReqResFilter",
				FilterRegistrationBean.class);
		assertTrue(registration.getFilter() instanceof ReqResFilter);
		assertEquals(Collections.singleton("/v1/policymanager/*"), registration.getUrlPatterns());
		assertEquals(1, registration.getOrder());
		// not a Filter bean: Spring Boot would otherwise register it a second time on every URL
		assertTrue(applicationContext.getBeansOfType(ReqResFilter.class).isEmpty());
	}

	@Test
	public void scheduledJobsAreThePartnerJobsOnly() {
		List<String> cronJobs = new ArrayList<>();
		List<String> fixedRateJobs = new ArrayList<>();
		for (ScheduledTask scheduledTask : scheduledAnnotationBeanPostProcessor.getScheduledTasks()) {
			Task task = scheduledTask.getTask();
			String job = task.getRunnable().toString();
			if (!job.startsWith("io.mosip.pms.")) {
				continue;
			}
			assertFalse(job, job.startsWith("io.mosip.pms.policy."));
			if (task instanceof CronTask) {
				cronJobs.add(job);
			} else if (task instanceof FixedRateTask) {
				fixedRateJobs.add(job);
			}
		}
		assertEquals(cronJobs.toString(), 11, cronJobs.size());
		assertEquals(fixedRateJobs.toString(), 1, fixedRateJobs.size());
		for (String job : cronJobs) {
			assertTrue(job, job.startsWith("io.mosip.pms.notification.job.BatchJobScheduler."));
		}
		assertTrue(fixedRateJobs.get(0).startsWith("io.mosip.pms.notification.job.PartnerNotificationScheduledJob."));
	}

	@Test
	public void authorizedRolesBeanServesPartnerAndPolicyRoles() {
		Object bean = applicationContext.getBean("authorizedRoles");
		assertTrue(bean instanceof AuthorizedRolesDto);
		AuthorizedRolesDto roles = (AuthorizedRolesDto) bean;
		// policy role keys (from bootstrap.properties) and partner role keys (from test properties)
		assertEquals(List.of("PARTNER_ADMIN", "POLICYMANAGER"), roles.getGetallpolicies());
		assertNotNull(roles.getGetpartnerspartnerid());
		assertEquals(1, applicationContext.getBeansOfType(AuthorizedRolesDto.class).size());
	}

	@Test
	public void auditUtilBeansAreKeptApart() {
		assertTrue(applicationContext.getBean("auditUtil") instanceof io.mosip.pms.device.util.AuditUtil);
		assertTrue(applicationContext.getBean("policyAuditUtil") instanceof io.mosip.pms.policy.util.AuditUtil);
	}

	@Test
	public void openApiHasPartnerAndPolicyGroups() {
		Map<String, GroupedOpenApi> groups = applicationContext.getBeansOfType(GroupedOpenApi.class);
		Set<String> names = new TreeSet<>();
		groups.values().forEach(group -> {
			names.add(group.getGroup());
			if ("partner".equals(group.getGroup())) {
				assertEquals(List.of("/v1/partnermanager/**"), group.getPathsToMatch());
			} else if ("policy".equals(group.getGroup())) {
				assertEquals(List.of("/v1/policymanager/**"), group.getPathsToMatch());
			}
		});
		assertEquals(new TreeSet<>(List.of("partner", "policy")), names);
	}

	@Test
	public void policyAuditUtilUsesTheRestTemplateBeanNamedRestTemplate() {
		Object auditUtil = applicationContext.getBean("policyAuditUtil");
		assertSame(applicationContext.getBean("restTemplate"), ReflectionTestUtils.getField(auditUtil, "restTemplate"));
	}

	@Test
	public void policyAndPartnerInputValidatorsKeepTheirRegex() {
		InputValidator partner = applicationContext.getBean("inputValidator", InputValidator.class);
		// the policy controller holds its own validator (not a bean, so partner @MockitoBean InputValidator still works)
		Object controller = AopTestUtils.getUltimateTargetObject(applicationContext.getBean(PolicyManagementController.class));
		InputValidator policy = (InputValidator) ReflectionTestUtils.getField(controller, "inputValidator");
		assertEquals(1, applicationContext.getBeansOfType(InputValidator.class).size());
		partner.validateRequestInput("name", "group\\1");
		try {
			policy.validateRequestInput("name", "group\\1");
			fail("policy input validator accepted a backslash");
		} catch (RequestException e) {
			assertEquals(ValidationErrorCode.INVALID_INPUT_VALUE.getErrorCode(), e.getErrors().get(0).getErrorCode());
		}
		policy.validateRequestInput("name", "group 1");
	}
}
