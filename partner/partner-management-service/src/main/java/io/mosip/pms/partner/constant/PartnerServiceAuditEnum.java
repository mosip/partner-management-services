/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.constant;

import io.mosip.pms.partner.manager.constant.AuditConstant;

public enum PartnerServiceAuditEnum {

	REGISTER_PARTNER("PMS_PRT_101", AuditConstant.AUDIT_SYSTEM, "POST REGISTER PARTNER", "Registering the partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	REGISTER_PARTNER_SUCCESS("PMS_PRT_201", AuditConstant.AUDIT_SYSTEM, "POST REGISTER PARTNER",
			"Registering the partner success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	REGISTER_PARTNER_FAILURE("PMS_PRT_401", AuditConstant.AUDIT_SYSTEM, "POST REGISTER PARTNER",
			"Registering the partner failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_CA_CERT("PMS_PRT_102", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING CA CERT", "Uploading CA cert",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_CA_CERT_SUCCESS("PMS_PRT_202", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING CA CERT",
			"Uploading CA cert success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_CA_CERT_FAILURE("PMS_PRT_402", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING CA CERT",
			"Uploading CA cert failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_PARTNER_CERT("PMS_PRT_103", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING PARTNER CERT",
			"Uploading Partner cert", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_PARTNER_CERT_SUCCESS("PMS_PRT_203", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING PARTNER CERT",
			"Uploading Partner cert success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPLOAD_PARTNER_CERT_FAILURE("PMS_PRT_403", AuditConstant.AUDIT_SYSTEM, "POST UPLOADING PARTNER CERT",
			"Uploading Partner cert failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_API_REQUEST("PMS_PRT_104", AuditConstant.AUDIT_SYSTEM, "PATCH REQUEST FOR API KEY", "Requesting for API Key",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_API_REQUEST_SUCCESS("PMS_PRT_204", AuditConstant.AUDIT_SYSTEM, "PATCH REQUEST FOR API KEY",
			"Requesting for API Key success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_API_REQUEST_FAILURE("PMS_PRT_404", AuditConstant.AUDIT_SYSTEM, "PATCH REQUEST FOR API KEY",
			"Requesting for API Key failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPDATE_PARTNER("PMS_PRT_105", AuditConstant.AUDIT_SYSTEM, "PUT UPDATE PARTNER", "Updating Partner ",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPDATE_PARTNER_SUCCESS("PMS_PRT_205", AuditConstant.AUDIT_SYSTEM, "PUT UPDATE PARTNER", "Updating Partner success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	UPDATE_PARTNER_FAILURE("PMS_PRT_405", AuditConstant.AUDIT_SYSTEM, "PUT UPDATE PARTNER", "Updating Partner failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_CONTACTS("PMS_PRT_106", AuditConstant.AUDIT_SYSTEM, "POST ADD CONTACTS", "Adding contacts ",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_CONTACTS_SUCCESS("PMS_PRT_206", AuditConstant.AUDIT_SYSTEM, "POST ADD CONTACTS", "Adding contacts success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_CONTACTS_FAILURE("PMS_PRT_406", AuditConstant.AUDIT_SYSTEM, "POST ADD CONTACTS", "Adding contacts failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_BIO_EXTRACTORS("PMS_PRT_107", AuditConstant.AUDIT_SYSTEM, "POST ADD BIO EXTRACTORS", "Adding bio extractors ",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_BIO_EXTRACTORS_SUCCESS("PMS_PRT_207", AuditConstant.AUDIT_SYSTEM, "POST ADD BIO EXTRACTORS",
			"Adding bio extractors success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ADD_BIO_EXTRACTORS_FAILURE("PMS_PRT_407", AuditConstant.AUDIT_SYSTEM, "POST ADD BIO EXTRACTORS",
			"Adding bio extractors failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_CREDENTIAL_TYPE("PMS_PRT_108", AuditConstant.AUDIT_SYSTEM, "POST MAP POLICY CREDENTIAL TYPE",
			"Mapping policy and credential type ", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_CREDENTIAL_TYPE_SUCCESS("PMS_PRT_208", AuditConstant.AUDIT_SYSTEM, "POST MAP POLICY CREDENTIAL TYPE",
			"Mapping policy and credential type success", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MAP_POLICY_CREDENTIAL_TYPE_FAILURE("PMS_PRT_408", AuditConstant.AUDIT_SYSTEM, "POST MAP POLICY CREDENTIAL TYPE",
			"Mapping policy and credential type failed", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER("PMS_PRT_109", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER", "Searching Partner ",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_SUCCESS("PMS_PRT_209", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER",
			"Searching Partner success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_FAILURE("PMS_PRT_409", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER", "Searching Partner failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_TYPE("PMS_PRT_110", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER TYPE", "Searching Partner type",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_TYPE_SUCCESS("PMS_PRT_210", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER TYPE",
			"Searching Partner type success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_TYPE_FAILURE("PMS_PRT_410", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER TYPE",
			"Searching Partner type failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY("PMS_PRT_111", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER APIKEY",
			"Searching Partner apikey", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY_SUCCESS("PMS_PRT_211", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER APIKEY",
			"Searching Partner apikey success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY_FAILURE("PMS_PRT_411", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER APIKEY",
			"Searching Partner apikey failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY_REQUEST("PMS_PRT_112", AuditConstant.AUDIT_SYSTEM, "POST SEARCH PARTNER APIKEY REQUEST",
			"Searching Partner apikey request", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY_REQUEST_SUCCESS("PMS_PRT_212", AuditConstant.AUDIT_SYSTEM,
			"POST SEARCH PARTNER APIKEY REQUEST", "Searching Partner apikey request success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SEARCH_PARTNER_APIKEY_REQUEST_FAILURE("PMS_PRT_412", AuditConstant.AUDIT_SYSTEM,
			"POST SEARCH PARTNER APIKEY REQUEST", "Searching Partner apikey request failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER("PMS_PRT_113", AuditConstant.AUDIT_SYSTEM, "POST FILTER PARTNER", "Filtering Partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER_SUCCESS("PMS_PRT_213", AuditConstant.AUDIT_SYSTEM, "POST FILTER PARTNER",
			"Filtering Partner success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID",
			"NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER_FAILURE("PMS_PRT_413", AuditConstant.AUDIT_SYSTEM, "POST FILTER PARTNER", "Filtering Partner failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER_APIKEY_REQUESTS("PMS_PRT_114", AuditConstant.AUDIT_SYSTEM, "POST FILTER PARTNER APIKEY REQUESTS",
			"Filtering Partner apikey requests", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER_APIKEY_REQUESTS_SUCCESS("PMS_PRT_214", AuditConstant.AUDIT_SYSTEM,
			"POST FILTER PARTNER APIKEY REQUESTS", "Filtering Partner apikey requests success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FILTER_PARTNER_APIKEY_REQUESTS_FAILURE("PMS_PRT_414", AuditConstant.AUDIT_SYSTEM,
			"POST FILTER PARTNER APIKEY REQUESTS", "Filtering Partner apikey requests failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_CERT("PMS_PRT_115", AuditConstant.AUDIT_SYSTEM, "GET PARTNER CERT", "Retrieving partner cert",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_CERT_SUCCESS("PMS_PRT_215", AuditConstant.AUDIT_SYSTEM, "GET PARTNER CERT",
			"Retrieving partner cert success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_CERT_FAILURE("PMS_PRT_415", AuditConstant.AUDIT_SYSTEM, "GET PARTNER CERT",
			"Retrieving partner cert failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEYS("PMS_PRT_117", AuditConstant.AUDIT_SYSTEM, "GET PARTNER APIKEY REQUESTS",
			"Retrieving partner apikey requests", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEYS_SUCCESS("PMS_PRT_217", AuditConstant.AUDIT_SYSTEM, "GET PARTNER APIKEY REQUESTS",
			"Retrieving partner apikey requests success", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEYS_FAILURE("PMS_PRT_417", AuditConstant.AUDIT_SYSTEM, "GET PARTNER APIKEY REQUESTS",
			"Retrieving partner apikey requests failed", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEY_STATUS("PMS_PRT_118", AuditConstant.AUDIT_SYSTEM, "GET PARTNER APIKEY REQUEST STATUS",
			"Retrieving partner apikey status", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEY_STATUS_SUCCESS("PMS_PRT_218", AuditConstant.AUDIT_SYSTEM,
			"GET PARTNER APIKEY REQUEST STATUS", "Retrieving partner apikey status success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_APIKEY_STATUS_FAILURE("PMS_PRT_418", AuditConstant.AUDIT_SYSTEM,
			"GET PARTNER APIKEY REQUEST STATUS", "Retrieving partner apikey status failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER("PMS_PRT_119", AuditConstant.AUDIT_SYSTEM, "GET PARTNER ", "Retrieving partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_SUCCESS("PMS_PRT_219", AuditConstant.AUDIT_SYSTEM, "GET PARTNER ", "Retrieving partner success",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	RETRIVE_PARTNER_FAILURE("PMS_PRT_419", AuditConstant.AUDIT_SYSTEM, "GET PARTNER ", "Retrieving partner failed",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_GROUP("PMS_PRT_121", AuditConstant.AUDIT_SYSTEM, "PUT MAP POLICY GROUP",
			"Mapping policy group to partner", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_GROUP_SUCCESS("PMS_PRT_221", AuditConstant.AUDIT_SYSTEM, "PUT MAP POLICY GROUP",
			"Mapping policy group to partner success", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MAP_POLICY_GROUP_FAILURE("PMS_PRT_421", AuditConstant.AUDIT_SYSTEM, "PUT MAP POLICY GROUP",
			"Mapping policy group to partner failed", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MAP_POLICY_PARTNER("PMS_PRT_122", AuditConstant.AUDIT_SYSTEM, "POST REQUEST FOR POLICY MAP",
			"Requesting for policy mapping", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_PARTNER_SUCCESS("PMS_PRT_222", AuditConstant.AUDIT_SYSTEM, "POST REQUEST FOR POLICY MAP",
			"Requesting for policy mapping success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	MAP_POLICY_PARTNER_FAILURE("PMS_PRT_422", AuditConstant.AUDIT_SYSTEM, "POST REQUEST FOR POLICY MAP",
			"Requesting for policy mapping failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	ROOT_CERTIFICATE_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_001", AuditConstant.AUDIT_SYSTEM,
			"ROOT CERTIFICATE EXPIRY NOTIFICATION SUCCESS",
			"CA certificate expiry notification created for partner admin", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	ROOT_CERTIFICATE_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_002", AuditConstant.AUDIT_SYSTEM,
			"ROOT CERTIFICATE EXPIRY NOTIFICATION FAILURE",
			"CA certificate expiry notification creation failed for partner admin", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	ROOT_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_003", AuditConstant.AUDIT_SYSTEM,
			"ROOT CERTIFICATE EXPIRY NOTIFICATION EMAIL SUCCESS",
			"CA certificate expiry notification email sent for partner admin", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	ROOT_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_004", AuditConstant.AUDIT_SYSTEM,
			"ROOT CERTIFICATE EXPIRY NOTIFICATION EMAIL FAILURE",
			"CA certificate expiry notification email failed for partner admin", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	INTERMEDIATE_CERTIFICATE_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_005", AuditConstant.AUDIT_SYSTEM,
			"INTERMEDIATE CERTIFICATE EXPIRY NOTIFICATION SUCCESS",
			"Intermediate CA certificate expiry notification created for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	INTERMEDIATE_CERTIFICATE_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_006", AuditConstant.AUDIT_SYSTEM,
			"INTERMEDIATE CERTIFICATE EXPIRY NOTIFICATION FAILURE",
			"Intermediate CA certificate expiry notification creation failed for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	INTERMEDIATE_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_007", AuditConstant.AUDIT_SYSTEM,
			"INTERMEDIATE CERTIFICATE EXPIRY NOTIFICATION EMAIL SUCCESS",
			"Intermediate CA certificate expiry notification email sent for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	INTERMEDIATE_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_008", AuditConstant.AUDIT_SYSTEM,
			"INTERMEDIATE CERTIFICATE EXPIRY NOTIFICATION EMAIL FAILURE",
			"Intermediate CA certificate expiry notification email failed for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	PARTNER_CERTIFICATE_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_009", AuditConstant.AUDIT_SYSTEM,
			"PARTNER CERTIFICATE EXPIRY NOTIFICATION SUCCESS",
			"Partner certificate expiry notification created for partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	PARTNER_CERTIFICATE_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_010", AuditConstant.AUDIT_SYSTEM,
			"PARTNER CERTIFICATE EXPIRY NOTIFICATION FAILURE",
			"Partner certificate expiry notification creation failed for partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	PARTNER_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_011", AuditConstant.AUDIT_SYSTEM,
			"PARTNER CERTIFICATE EXPIRY NOTIFICATION EMAIL SUCCESS",
			"Partner certificate expiry notification email sent to partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	PARTNER_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_012", AuditConstant.AUDIT_SYSTEM,
			"PARTNER CERTIFICATE EXPIRY NOTIFICATION EMAIL FAILURE",
			"Partner certificate expiry notification email failed for partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	WEEKLY_SUMMARY_NOTIFICATION_SUCCESS("PMS_NOTIF_013", AuditConstant.AUDIT_SYSTEM,
			"WEEKLY SUMMARY NOTIFICATION SUCCESS", "Weekly summary notification created for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	WEEKLY_SUMMARY_NOTIFICATION_FAILURE("PMS_NOTIF_014", AuditConstant.AUDIT_SYSTEM,
			"WEEKLY SUMMARY NOTIFICATION FAILURE", "Weekly summary notification creation failed for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	WEEKLY_SUMMARY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_015", AuditConstant.AUDIT_SYSTEM,
			"WEEKLY SUMMARY NOTIFICATION EMAIL SUCCESS", "Weekly summary notification email sent to partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	WEEKLY_SUMMARY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_016", AuditConstant.AUDIT_SYSTEM,
			"WEEKLY SUMMARY NOTIFICATION EMAIL FAILURE", "Weekly summary notification email failed for partner admin",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FTM_CHIP_CERTIFICATE_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_017", AuditConstant.AUDIT_SYSTEM,
			"FTM_CHIP_CERTIFICATE_EXPIRY NOTIFICATION SUCCESS",
			"FTM chip certificate expiry notification created for FTM provider", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	FTM_CHIP_CERTIFICATE_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_018", AuditConstant.AUDIT_SYSTEM,
			"FTM_CHIP_CERTIFICATE_EXPIRY NOTIFICATION FAILURE",
			"FTM chip certificate expiry notification creation failed for FTM provider",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	FTM_CHIP_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_019", AuditConstant.AUDIT_SYSTEM,
			"FTM_CHIP_CERTIFICATE_EXPIRY NOTIFICATION EMAIL SUCCESS",
			"FTM chip certificate expiry notification email sent to FTM provider", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	FTM_CHIP_CERTIFICATE_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_020", AuditConstant.AUDIT_SYSTEM,
			"FTM_CHIP_CERTIFICATE_EXPIRY NOTIFICATION EMAIL FAILURE",
			"FTM chip certificate expiry notification email failed for FTM provider", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	SBI_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_021", AuditConstant.AUDIT_SYSTEM, "SBI_EXPIRY NOTIFICATION SUCCESS",
			"SBI certificate expiry notification created for device provider", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	SBI_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_022", AuditConstant.AUDIT_SYSTEM, "SBI_EXPIRY NOTIFICATION FAILURE",
			"SBI expiry notification creation failed for device provider", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	SBI_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_023", AuditConstant.AUDIT_SYSTEM,
			"SBI_EXPIRY NOTIFICATION EMAIL SUCCESS", "SBI expiry notification email sent to device provider",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SBI_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_024", AuditConstant.AUDIT_SYSTEM,
			"SBI_EXPIRY NOTIFICATION EMAIL FAILURE", "SBI expiry notification email failed for device provider",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	API_KEY_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_025", AuditConstant.AUDIT_SYSTEM,
			"API_KEY_EXPIRY NOTIFICATION SUCCESS", "API key expiry notification created for the auth partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	API_KEY_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_026", AuditConstant.AUDIT_SYSTEM,
			"API_KEY_EXPIRY NOTIFICATION FAILURE", "API key expiry notification creation failed for the auth partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	API_KEY_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_027", AuditConstant.AUDIT_SYSTEM,
			"API_KEY_EXPIRY NOTIFICATION EMAIL SUCCESS", "API key expiry notification email sent to the auth partner",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE",
			AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	API_KEY_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_028", AuditConstant.AUDIT_SYSTEM,
			"API_KEY_EXPIRY NOTIFICATION EMAIL FAILURE",
			"API key expiry notification email failed for the auth partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MISP_LICENSE_KEY_EXPIRY_NOTIFICATION_SUCCESS("PMS_NOTIF_029", AuditConstant.AUDIT_SYSTEM,
			"MISP_LICENSE_KEY_EXPIRY NOTIFICATION SUCCESS",
			"MISP license key expiry notification created for MISP partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MISP_LICENSE_KEY_EXPIRY_NOTIFICATION_FAILURE("PMS_NOTIF_030", AuditConstant.AUDIT_SYSTEM,
			"MISP_LICENSE_KEY_EXPIRY NOTIFICATION FAILURE",
			"MISP license key expiry notification creation failed for MISP partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MISP_LICENSE_KEY_EXPIRY_NOTIFICATION_EMAIL_SUCCESS("PMS_NOTIF_031", AuditConstant.AUDIT_SYSTEM,
			"MISP_LICENSE_KEY_EXPIRY NOTIFICATION EMAIL SUCCESS",
			"MISP license key expiry notification email sent to MISP partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	MISP_LICENSE_KEY_EXPIRY_NOTIFICATION_EMAIL_FAILURE("PMS_NOTIF_032", AuditConstant.AUDIT_SYSTEM,
			"MISP_LICENSE_KEY_EXPIRY NOTIFICATION EMAIL FAILURE",
			"MISP license key expiry notification email failed for MISP partner", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	DEACTIVATE_EXPIRED_API_KEY_SUCCESS("PMS_PRT_800", AuditConstant.AUDIT_SYSTEM,
			"Expired API Key Deactivation Success",
			"API key successfully deactivated on expiry by ApiKeyExpiryAutoDeactivationTasklet.", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID
	),
	DEACTIVATE_EXPIRED_API_KEY_FAILURE("PMS_PRT_801", AuditConstant.AUDIT_SYSTEM,
			"Expired API Key Deactivation Failure",
			"Failed to deactivate expired API key via ApiKeyExpiryAutoDeactivationTasklet.",
			AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID
	),
	DEACTIVATE_EXPIRED_SBI_SUCCESS("AUT-017", AuditConstant.AUDIT_SYSTEM,
			"DEACTIVATE EXPIRED SBI SUCCESS",
			"SbiAutoDeactivationTasklet successfully deactivated expired SBI", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	DEACTIVATE_EXPIRED_SBI_FAILURE("AUT-018", AuditConstant.AUDIT_SYSTEM,
			"DEACTIVATE EXPIRED SBI FAILURE",
			"Deactivation of expired SBI failed in SbiAutoDeactivationTasklet.", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	REJECT_DEVICE_WITH_EXPIRED_SBI_SUCCESS("AUT-019", AuditConstant.AUDIT_SYSTEM,
			"REJECT DEVICE WITH EXPIRED SBI SUCCESS",
			"SbiAutoDeactivationTasklet successfully rejected pending_approval device associated with expired SBI.", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	DEACTIVATE_DEVICE_WITH_EXPIRED_SBI_SUCCESS("AUT-020", AuditConstant.AUDIT_SYSTEM,
			"DEACTIVATE DEVICE WITH EXPIRED SBI SUCCESS",
			"SbiAutoDeactivationTasklet successfully deactivated approved device associated with expired SBI.", AuditConstant.PARTNER_MODULE_ID,
			AuditConstant.PARTNER_MODULE_NAME, "NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME,
			AuditConstant.APPLICATION_ID),
	SUBMIT_BIO_EXTRACT_REQUEST_SUCCESS("PMS_PRT_481", AuditConstant.AUDIT_SYSTEM, "POST BIO EXTRACT REQUEST",
			"Submit bio extract request success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_BIO_EXTRACT_REQUEST_FAILURE("PMS_PRT_482", AuditConstant.AUDIT_SYSTEM, "POST BIO EXTRACT REQUEST",
			"Submit bio extract request failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_CREDENTIAL_TYPE_REQUEST_SUCCESS("PMS_PRT_483", AuditConstant.AUDIT_SYSTEM, "POST CREDENTIAL TYPE REQUEST",
			"Submit credential type request success", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID),
	SUBMIT_CREDENTIAL_TYPE_REQUEST_FAILURE("PMS_PRT_484", AuditConstant.AUDIT_SYSTEM, "POST CREDENTIAL TYPE REQUEST",
			"Submit credential type request failed", AuditConstant.PARTNER_MODULE_ID, AuditConstant.PARTNER_MODULE_NAME,
			"NO_ID", "NO_ID_TYPE", AuditConstant.APPLICATION_NAME, AuditConstant.APPLICATION_ID);

	private final String eventId;

	private final String type;

	private String name;

	private String description;

	private String moduleId;

	private String moduleName;

	private String id;

	private String idType;

	private String applicationId;

	private String applicationName;

	private PartnerServiceAuditEnum(String eventId, String type, String name, String description, String moduleId,
			String moduleName, String id, String idType, String applicationId, String applicationName) {
		this.eventId = eventId;
		this.type = type;
		this.name = name;
		this.description = description;
		this.moduleId = moduleId;
		this.moduleName = moduleName;
		this.id = id;
		this.idType = idType;
		this.applicationId = applicationId;
		this.applicationName = applicationName;

	}

	public String getEventId() {
		return eventId;
	}

	public String getType() {
		return type;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getModuleId() {
		return moduleId;
	}

	public String getModuleName() {
		return moduleName;
	}

	public String getId() {
		return id;
	}

	public String getIdType() {
		return idType;
	}

	public void setDescription(String des) {
		this.description = des;
	}

	public String getApplicationId() {
		return applicationId;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getApplicationName() {
		return applicationName;
	}

	/*
	 * Replace %s value in description and id with second parameter passed
	 */
	public static PartnerServiceAuditEnum getPartnerManageEnumWithValue(PartnerServiceAuditEnum e, String s) {
		e.setDescription(String.format(e.getDescription(), s));
		if (e.getId().equalsIgnoreCase("%s"))
			e.setId(s);
		return e;
	}
}
