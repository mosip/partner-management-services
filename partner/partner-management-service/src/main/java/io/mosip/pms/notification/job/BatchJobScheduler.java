/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

/* 
 * Copyright
 * 
 */
package io.mosip.pms.notification.job;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.pms.common.util.PMSLogger;

/**
 * This class is a job scheduler of batch in which jobs are getting executed
 * based on cron expressions
 */
@RefreshScope
@Component
@EnableScheduling
public class BatchJobScheduler {

	private Logger log = PMSLogger.getLogger(BatchJobScheduler.class);

	private static final String LOGDISPLAY = "{} - {} - {}";

	private static final String JOB_STATUS = "Job's status";

	@Autowired
	private JobLauncher jobLauncher;

	@Qualifier("rootAndIntermediateCertificateExpiryJob")
	@Autowired
	private Job rootAndIntermediateCertificateExpiryJob;

	@Qualifier("partnerCertificateExpiryJob")
	@Autowired
	private Job partnerCertificateExpiryJob;

	@Qualifier("weeklyNotificationsJob")
	@Autowired
	private Job weeklyNotificationsJob;

	@Qualifier("deletePastNotificationsJob")
	@Autowired
	private Job deletePastNotificationsJob;

	@Qualifier("ftmChipExpiryNotificationsJob")
	@Autowired
	private Job ftmChipExpiryNotificationsJob;

	@Qualifier("sbiExpiryNotificationsJob")
	@Autowired
	private Job sbiExpiryNotificationsJob;

	@Qualifier("apiKeyExpiryNotificationsJob")
	@Autowired
	private Job apiKeyExpiryNotificationsJob;

	@Qualifier("sbiExpiryAutoDeactivationJob")
	@Autowired
	private Job sbiExpiryAutoDeactivationJob;

	@Qualifier("apiKeyExpiryAutoDeactivationJob")
	@Autowired
	private Job apiKeyExpiryAutoDeactivationJob;

	@Qualifier("mispLicenseExpiryAutoDeactivationJob")
	@Autowired
	private Job mispLicenseExpiryAutoDeactivationJob;

	@Qualifier("mispLicenseExpiryNotificationsJob")
	@Autowired
	private Job mispLicenseExpiryNotificationsJob;

	@Scheduled(cron = "${mosip.pms.batch.job.root.intermediate.cert.expiry.cron.schedule}")
	public void rootCertificateExpiryScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(rootAndIntermediateCertificateExpiryJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "RootAndIntermediateCertificateExpiryJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.partner.cert.expiry.cron.schedule}")
	public void partnerCertificateExpiryScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(partnerCertificateExpiryJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "PartnerCertificateExpiryJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.delete.past.notifications.cron.schedule}")
	public void deletePastNotificationScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(deletePastNotificationsJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "deletePastNotificationsJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.weekly.notifications.cron.schedule}")
	public void weeklyNotificationScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(weeklyNotificationsJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "weeklyNotificationsJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.ftm.chip.expiry.notifications.cron.schedule}")
	public void ftmChipExpiryNotificationsScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(ftmChipExpiryNotificationsJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "ftmChipExpiryNotificationsJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.sbi.expiry.notifications.cron.schedule}")
	public void sbiExpiryNotificationsScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(sbiExpiryNotificationsJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "sbiExpiryNotificationsJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.api.key.expiry.notifications.cron.schedule}")
	public void apiKeyExpiryNotificationsScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(apiKeyExpiryNotificationsJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "apiKeyExpiryNotificationsJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.sbi.expiry.auto.deactivation.cron.schedule}")
	public void sbiExpiryAutoDeactivationScheduler() {

		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(sbiExpiryAutoDeactivationJob, jobParam);

			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());

		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				 | InvalidJobParametersException e) {

			log.error(LOGDISPLAY, "sbiExpiryAutoDeactivationJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.api.key.expiry.auto.deactivation.cron.schedule}")
	public void apiKeyExpiryAutoDeactivationScheduler() {
		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(apiKeyExpiryAutoDeactivationJob, jobParam);
			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());
		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {
			log.error(LOGDISPLAY, "ApiKeyExpiryAutoDeactivationJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.misp.license.expiry.auto.deactivation.cron.schedule}")
	public void mispLicenseExpiryAutoDeactivationScheduler() {
		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(mispLicenseExpiryAutoDeactivationJob, jobParam);
			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());
		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {
			log.error(LOGDISPLAY, "MispLicenseExpiryAutoDeactivationJob failed", e.getMessage(), null);
		}
	}

	@Scheduled(cron = "${mosip.pms.batch.job.misp.license.key.expiry.notifications.cron.schedule}")
	public void mispLicenseExpiryNotificationsScheduler() {
		JobParameters jobParam = new JobParametersBuilder().addLong("updateStatusTime", System.currentTimeMillis())
				.toJobParameters();
		try {
			JobExecution jobExecution = jobLauncher.run(mispLicenseExpiryNotificationsJob, jobParam);
			log.info(LOGDISPLAY, JOB_STATUS, String.valueOf(jobExecution.getId()), jobExecution.getStatus().toString());
		} catch (JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException
				| InvalidJobParametersException e) {
			log.error(LOGDISPLAY, "MispLicenseExpiryNotificationsJob failed", e.getMessage(), null);
		}
	}

}
