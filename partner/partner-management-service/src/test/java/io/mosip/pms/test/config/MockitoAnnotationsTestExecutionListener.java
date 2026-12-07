/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import org.mockito.MockitoAnnotations;
import org.springframework.core.Ordered;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.support.AbstractTestExecutionListener;

/**
 * Initialises Mockito's {@code @Mock}, {@code @Spy}, {@code @Captor} and
 * {@code @InjectMocks} fields of a Spring JUnit 4 test instance. Spring Boot 4
 * dropped the listener that did this for {@code @SpringBootTest} classes, which
 * left those fields null (MOSIP-45835). Runs before dependency injection, as the
 * Boot 3 listener did.
 */
public class MockitoAnnotationsTestExecutionListener extends AbstractTestExecutionListener {

	private static final String CLOSEABLE_ATTRIBUTE = MockitoAnnotationsTestExecutionListener.class.getName()
			+ ".closeable";

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE + 1950;
	}

	@Override
	public void prepareTestInstance(TestContext testContext) throws Exception {
		if (hasMockitoAnnotations(testContext.getTestClass())) {
			testContext.setAttribute(CLOSEABLE_ATTRIBUTE, MockitoAnnotations.openMocks(testContext.getTestInstance()));
		}
	}

	@Override
	public void afterTestMethod(TestContext testContext) throws Exception {
		Object closeable = testContext.removeAttribute(CLOSEABLE_ATTRIBUTE);
		if (closeable instanceof AutoCloseable) {
			((AutoCloseable) closeable).close();
		}
	}

	private static boolean hasMockitoAnnotations(Class<?> testClass) {
		for (Class<?> type = testClass; type != null && type != Object.class; type = type.getSuperclass()) {
			for (Field field : type.getDeclaredFields()) {
				for (Annotation annotation : field.getAnnotations()) {
					if (annotation.annotationType().getName().startsWith("org.mockito.")) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
