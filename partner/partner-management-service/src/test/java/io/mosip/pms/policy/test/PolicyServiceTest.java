/**
 *
 */
package io.mosip.pms.policy.test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

import io.mosip.pms.common.helper.FilterHelper;
import io.mosip.pms.common.helper.SearchHelper;
import io.mosip.pms.common.helper.WebSubPublisher;
import io.mosip.pms.common.util.PageUtils;
import io.mosip.pms.common.validator.FilterColumnValidator;
import io.mosip.pms.config.PartnerManagerDataSourceConfig;
import io.mosip.pms.config.PmsApiPathConfig;
import io.mosip.pms.partner.dto.AuthorizedRolesDto;

/**
 * @author Nagarjuna
 *
 */
@Import(value = { WebSubPublisher.class, SearchHelper.class, FilterHelper.class, PageUtils.class,
		FilterColumnValidator.class,
		// merged into partner-management-service (MOSIP-45834): JPA config, role bean and API path prefixes
		PartnerManagerDataSourceConfig.class, AuthorizedRolesDto.class, PmsApiPathConfig.class })
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@ComponentScan(basePackages = { "io.mosip.pms.policy.*", "io.mosip.pms.common.*",
		"io.mosip.kernel.websub.api.config", "io.mosip.kernel.templatemanager" })
public class PolicyServiceTest {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		SpringApplication.run(PolicyServiceTest.class, args);

	}

}