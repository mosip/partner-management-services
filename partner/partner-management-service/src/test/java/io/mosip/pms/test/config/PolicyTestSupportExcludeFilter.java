/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.test.config;

import java.io.IOException;

import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.stereotype.Component;

/**
 * Keeps the policy test support classes (their own {@code @SpringBootApplication}
 * bootstrap and test configurations in {@value #POLICY_TEST_PACKAGE_PREFIX}*)
 * out of the partner test contexts, which scan {@code io.mosip.pms.*}. It also keeps
 * the kernel auth-adapter beans ({@value #ADAPTER_PACKAGE_PREFIX}*) out: before kernel 1.4.1 the
 * adapter jar was excluded from the test classpath, and now that its bundle also carries
 * {@code LoginService} it must stay on the classpath but not contribute a security chain.
 * <p>
 * Used twice: as the exclude filter of {@code PartnerManagementServiceTest}'s
 * component scan, and as a {@link TypeExcludeFilter} bean consulted by the
 * application class's component scan.
 */
@Component
public class PolicyTestSupportExcludeFilter extends TypeExcludeFilter {

	/** Package prefix of the policy test support classes. */
	static final String POLICY_TEST_PACKAGE_PREFIX = "io.mosip.pms.policy.test.";

	/** Package prefix of the kernel default auth-adapter beans. */
	static final String ADAPTER_PACKAGE_PREFIX = "io.mosip.kernel.auth.defaultadapter.";

	/**
	 * @return true for every class in the policy test package or the adapter package
	 */
	@Override
	public boolean match(MetadataReader metadataReader, MetadataReaderFactory metadataReaderFactory)
			throws IOException {
		String className = metadataReader.getClassMetadata().getClassName();
		return className.startsWith(POLICY_TEST_PACKAGE_PREFIX) || className.startsWith(ADAPTER_PACKAGE_PREFIX);
	}

	@Override
	public boolean equals(Object obj) {
		return obj != null && getClass() == obj.getClass();
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
