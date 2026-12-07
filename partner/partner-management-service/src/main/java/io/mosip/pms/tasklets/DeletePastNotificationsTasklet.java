/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.tasklets;

import io.mosip.pms.common.entity.NotificationEntity;
import io.mosip.pms.common.repository.NotificationServiceRepository;
import io.mosip.pms.common.util.PMSLogger;

import io.mosip.kernel.core.logger.spi.Logger;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * This Batch Job deletes past notifications based on a configured time
 * threshold.
 */
@Component
public class DeletePastNotificationsTasklet implements org.springframework.batch.core.step.tasklet.Tasklet {

	private Logger log = PMSLogger.getLogger(DeletePastNotificationsTasklet.class);

	@Autowired
	private NotificationServiceRepository notificationServiceRepository;

	@Value("${mosip.pms.batch.job.past.notifications.deletion.period}")
	private Integer pastNotificationDeletionPeriod;

	@Value("${mosip.pms.batch.job.enable.past.notifications.deletion}")
	private Boolean enablePastNotificationDeletion;

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
		if (enablePastNotificationDeletion) {
			log.info("DeletePastNotificationsTasklet: START");
			deletePastNotifications();
			log.info("DeletePastNotificationsTasklet: DONE");
			return RepeatStatus.FINISHED;
		}
		return RepeatStatus.FINISHED;
	}

	private void deletePastNotifications() {
		try {
			LocalDate pastNotificationsDate = LocalDate.now().minusDays(pastNotificationDeletionPeriod);
			log.info("Fetching notifications older than {} days (before {}).", pastNotificationDeletionPeriod,
					pastNotificationsDate);

			// Fetch past notifications to delete
			List<NotificationEntity> notificationsToDelete = notificationServiceRepository
					.getPastNotifications(pastNotificationsDate);

			if (notificationsToDelete.isEmpty()) {
				log.info("No old notifications found. Skipping deletion.");
				return;
			}
			log.info("Found {} old notifications. Proceeding with deletion.", notificationsToDelete.size());
			List<NotificationEntity> deletedNotifications = new ArrayList<>();
			notificationsToDelete.forEach(notification -> {
				try {
					notificationServiceRepository.deleteById(notification.getId());
					deletedNotifications.add(notification);
					log.info("Successfully deleted Notification: {}", notification);
				} catch (Exception e) {
					log.error("Failed to delete notification for notification ID {}: {}", notification.getId(),
							e.getMessage());
				}
			});

			log.info("Deleted {} notifications.", deletedNotifications.size());
			deletedNotifications.forEach(notification -> log.info("Deleted Notification: {}", notification));

		} catch (Exception e) {
			log.error("Error occurred while deleting past notifications: {}", e.getMessage());
		}
	}
}
