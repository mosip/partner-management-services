/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.helper;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.kernel.core.util.DateUtils;
import io.mosip.kernel.core.websub.spi.PublisherClient;
import io.mosip.pms.common.constant.EventType;
import io.mosip.pms.common.dto.Event;
import io.mosip.pms.common.dto.EventModel;
import io.mosip.pms.common.dto.Type;
import io.mosip.pms.common.util.PMSLogger;

public class WebSubPublisher {

	private static final Logger logger = PMSLogger.getLogger(WebSubPublisher.class);
	
	@Value("${websub.publish.url}")
	private String webSubHubPublishUrl;
	
	@Autowired
	private PublisherClient<String, EventModel, HttpHeaders> pb;
	
	public void notify(EventType eventType,Map<String,Object> data,Type type) {
		sendEventToIDA(createEventModel(eventType,data,type));
	}
	
	private void sendEventToIDA(EventModel model) {
		try {
			logger.info(this.getClass().getSimpleName(), "sendEventToIDA", "Trying registering topic: " + model.getTopic());
			pb.registerTopic(model.getTopic(), webSubHubPublishUrl);
		} catch (Exception e) {
			//Exception will be there if topic already registered. Ignore that
			logger.warn(this.getClass().getSimpleName(), "sendEventToIDA", "Error in registering topic: " + model.getTopic() + " : " + e.getMessage() );
		}
		logger.info(this.getClass().getSimpleName(), "sendEventToIDA", "Publising event to topic: " + model.getTopic());
		pb.publishUpdate(model.getTopic(), model, MediaType.APPLICATION_JSON_VALUE, null, webSubHubPublishUrl);
	}
	
	private EventModel createEventModel(EventType eventType,Map<String,Object> data,Type type) {
		EventModel model = new EventModel();
		model.setPublisher(type.getName());
		String dateTime = DateUtils.formatToISOString(DateUtils.getUTCCurrentDateTime());
		model.setPublishedOn(dateTime);
		Event event = new Event();
		event.setTimestamp(dateTime);
		String eventId = UUID.randomUUID().toString();
		event.setId(eventId);
		event.setType(type);
		event.setData(data);
		model.setEvent(event);
		model.setTopic(eventType.toString());
		return model;
	}
}
