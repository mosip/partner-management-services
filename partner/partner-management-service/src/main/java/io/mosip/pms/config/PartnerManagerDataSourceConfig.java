/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaDialect;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaDialect;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import io.mosip.kernel.dataaccess.hibernate.repository.impl.HibernateRepositoryImpl;
import jakarta.persistence.EntityManagerFactory;

/**
 * PMS-owned JPA configuration. It replaces the kernel HibernateDaoConfig base
 * class, whose entity scan and repository scan cover every io.mosip package
 * and would register kernel entities and repositories that clash with the PMS
 * ones (MOSIP-45835, DESIGN 1, Q2). Settings are the same as the kernel class.
 *
 * @author Kamesh Shekhar Prasad
 */
@Configuration
@ConditionalOnProperty(name = "javax.persistence.jdbc.url")
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "entityManagerFactory", basePackages = "io.mosip.pms", repositoryBaseClass = HibernateRepositoryImpl.class)
public class PartnerManagerDataSourceConfig {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartnerManagerDataSourceConfig.class);

	private static final String INTERCEPTOR_KEY = "hibernate.ejb.interceptor";

	@Autowired
	private Environment environment;

	@Value("${hikari.maximumPoolSize:25}")
	private int maximumPoolSize;

	@Value("${hikari.validationTimeout:3000}")
	private int validationTimeout;

	@Value("${hikari.connectionTimeout:60000}")
	private int connectionTimeout;

	@Value("${hikari.idleTimeout:200000}")
	private int idleTimeout;

	@Value("${hikari.minimumIdle:0}")
	private int minimumIdle;

	@Bean
	public DataSource dataSource() {
		HikariConfig config = new HikariConfig();
		config.setDriverClassName(environment.getProperty("javax.persistence.jdbc.driver"));
		config.setJdbcUrl(environment.getProperty("javax.persistence.jdbc.url"));
		config.setUsername(environment.getProperty("javax.persistence.jdbc.user"));
		config.setPassword(environment.getProperty("javax.persistence.jdbc.password"));
		if (environment.containsProperty("javax.persistence.jdbc.schema")) {
			config.setSchema(environment.getProperty("javax.persistence.jdbc.schema"));
		}
		config.setMaximumPoolSize(maximumPoolSize);
		config.setValidationTimeout(validationTimeout);
		config.setConnectionTimeout(connectionTimeout);
		config.setIdleTimeout(idleTimeout);
		config.setMinimumIdle(minimumIdle);
		return new HikariDataSource(config);
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
		LocalContainerEntityManagerFactoryBean entityManagerFactory = new LocalContainerEntityManagerFactoryBean();
		entityManagerFactory.setDataSource(dataSource());
		entityManagerFactory.setPackagesToScan("io.mosip.pms");
		entityManagerFactory.setPersistenceUnitName("hibernate");
		entityManagerFactory.setJpaPropertyMap(jpaProperties());
		entityManagerFactory.setJpaVendorAdapter(jpaVendorAdapter());
		entityManagerFactory.setJpaDialect(jpaDialect());
		return entityManagerFactory;
	}

	@Bean
	public JpaVendorAdapter jpaVendorAdapter() {
		HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		vendorAdapter.setGenerateDdl(true);
		vendorAdapter.setShowSql(true);
		return vendorAdapter;
	}

	@Bean
	public JpaDialect jpaDialect() {
		return new HibernateJpaDialect();
	}

	@Bean
	public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
		JpaTransactionManager transactionManager = new JpaTransactionManager(entityManagerFactory);
		transactionManager.setDataSource(dataSource());
		transactionManager.setJpaDialect(jpaDialect());
		return transactionManager;
	}

	private Map<String, Object> jpaProperties() {
		HashMap<String, Object> jpaProperties = new HashMap<>();
		put(jpaProperties, "hibernate.hbm2ddl.auto", "update");
		put(jpaProperties, "hibernate.dialect", "org.hibernate.dialect.MySQL5Dialect");
		put(jpaProperties, "hibernate.show_sql", "true");
		put(jpaProperties, "hibernate.format_sql", "true");
		put(jpaProperties, "hibernate.connection.charSet", "utf8");
		put(jpaProperties, "hibernate.cache.use_second_level_cache", "false");
		put(jpaProperties, "hibernate.cache.use_query_cache", "false");
		put(jpaProperties, "hibernate.cache.use_structured_entries", "false");
		put(jpaProperties, "hibernate.generate_statistics", "false");
		put(jpaProperties, "hibernate.jdbc.lob.non_contextual_creation", "false");
		put(jpaProperties, "hibernate.current_session_context_class", "jta");
		put(jpaProperties, INTERCEPTOR_KEY, "hibernate.empty.interceptor");
		return jpaProperties;
	}

	private void put(Map<String, Object> properties, String key, String defaultValue) {
		if (INTERCEPTOR_KEY.equals(key)) {
			if (environment.containsProperty(key)) {
				try {
					properties.put(key, BeanUtils.instantiateClass(Class.forName(environment.getProperty(key))));
				} catch (ClassNotFoundException | org.springframework.beans.BeanInstantiationException e) {
					LOGGER.error("Error while configuring Interceptor.", e);
				}
			}
		} else {
			properties.put(key, environment.containsProperty(key) ? environment.getProperty(key) : defaultValue);
		}
	}
}
