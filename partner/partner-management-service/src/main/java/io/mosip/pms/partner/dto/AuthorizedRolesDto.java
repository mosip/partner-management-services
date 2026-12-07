/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;


@Component("authorizedRoles")
@ConfigurationProperties(prefix = "mosip.role.pms")
@Getter
@Setter
public class AuthorizedRolesDto {

	//OIDC Client Controller
	private List<String> postoidcclient;

	private List<String> putoidcclient;

	private List<String> getoidcclient;

	private List<String> postcreateoidcclient;

	private List<String> putupdateoidcclient;

	private List<String> getoidcclientdetails;

	private List<String> patchdeactivateoidcclient;

	//Device Detail controller
	private List<String> postdevicedetail;
	
	private List<String> putdevicedetail;
	
	private List<String> patchdevicedetail;
	
	private List<String> postdevicedetailsearch;
	
	private List<String> postdevicedetaildevicetypesearch;
	
	private List<String> postdevicedetailfiltervalues;
	
	private List<String> postdevicedetaildevicetypefiltervalues;
	
	private List<String> postdevicedetaildevicesubtypefiltervalues;
	
	//FTPChipDetail Controller
	
	private List<String> postftpchipdetail;
	
	private List<String> putftpchipdetail;
	
	private List<String> patchftpchipdetail;
	
	private List<String> postftpchipdetailuploadcertificate;
	
	private List<String> getftpchipdetailgetpartnercertificate;
	
	private List<String> postftpchipdetailsearch;

	private List<String> getpartnersftmchipdetails;

	private List<String> getallsbidetails;

	//Secure Biometric Interface controller
	
	private List<String> postsecurebiometricinterface;
	
	private List<String> putsecurebiometricinterface;
	
	private List<String> patchsecurebiometricinterface;
	
	private List<String> postsecurebiometricinterfacesearch;
	
	private List<String> putsecurebiometricinterfacedevicedetailsmap;
	
	private List<String> putsecurebiometricinterfacedevicedetailsmapremove;
	
	private List<String> postsecurebiometricinterfacedevicedetailsmapsearch;
	
	private List<String> postsecurebiometricinterfacefiltervalues;
	
	
	//partner controller

	private List<String> postpartnersbioextractors;
	
	private List<String> getpartnersbioextractors;
	
	private List<String> postpartnerscredentialtypepolicies;
	
	private List<String> getpartnerscredentialtypepolicies;

	private List<String> getpartnerscredentialtypes;

	private List<String> postpartnerscontactadd;
	
	private List<String> putpartners;
	
	private List<String> putpartnersnew;
	
	private List<String> getpartnerspartnerid;
	
	private List<String> getpartnersapikeyrequest;
	
	private List<String> postpartnerscacertificateupload;
	
	private List<String> postpartnerscertificateupload;
	
	private List<String> getpartnerscertificate;
	
	private List<String> postpartnerssearch;
	
	private List<String> postpartnerspartnertypesearch;
	
	private List<String> postpartnersfiltervalues;
	
	private List<String> postpartnersapikeyrequestfiltervalues;
	
	private List<String> postpartnersapikeyrequestsearch;
	
	private List<String> postpartnersapikeysearch;
	
	private List<String> putpartnerspolicygroup;
	
	private List<String> postpartnerspolicymap;
	
	private List<String> patchpartnersgenerateapikey;
	
	//partner manager controller
	
	private List<String> putpartnersapikeypolicies;
	
	private List<String> patchpartners;
	
	private List<String> getpartners;

	private List<String> getpartnersnew;
	
	private List<String> getpartnersapikey;
	
	private List<String> putpartnerspolicymapping;
	
	private List<String> patchpartnerspolicyapikeystatus;

	private List<String> patchupdatepartnerapikey;

	private List<String> getadminpartners;

	private List<String> postlinkpolicygrouptopartner;

	private List<String> postbioextractorconfigurations;

	private List<String> getbioextractorconfigurations;

	private List<String> getbioextractorconfigurationdetails;
	
	private List<String> patchbioextractorconfigurationdelete;

	//MISP License controller
	
	private List<String> postmisplicense;
	
	private List<String> putmisplicense;
	
	private List<String> getmisplicense;
	
	private List<String> getmisplicensekey;
	
	private List<String> postmispfiltervalues;
	
	private List<String> postmispsearch;

	private List<String> getallmisplicenses;

	private List<String> getmisplicensedetails;

	private List<String> postgeneratemisplicense;

	private List<String> patchdeactivatemisplicensekey;

	private List<String> putregeneratemisplicensekey;

	private List<String> getpartnercertificates;

	private List<String> getapikeysforauthpartners;

	private List<String> getoauthclients;

	private List<String> userconsent;

	private List<String> getsbidetails;

	private List<String> postadddevicetosbi;

	private List<String> postdevicewithsbimapping;

	private List<String> patchdeactivatedevice;

	private List<String> patchdeactivatesbi;

	private List<String> getftmchipdetails;

	private List<String> patchdeactivateftm;

	private List<String> getoriginalftmcertificate;

	private List<String> getpartnerdetails;

	private List<String> getallpartnerpolicymappingrequests;

	private List<String> getoauthpartnersclients;

	private List<String> getpartnersapikeyrequests;

	private List<String> getalldevicedetails;

	private List<String> gettrustcertificates;

	private List<String> getdownloadtrustcertificates;

	private List<String> getpartnersv3;

	private List<String> putnotificationseentimestamp;

	private List<String> getnotificationseentimestamp;

	//Notifications Controller

	private List<String> getnotifications;

	private List<String> patchdismissnotification;

	// Policy Management Controller (merged from policy-management-service, MOSIP-45834)
	private List<String> postpoliciesgroupnew;

	private List<String> putpoliciesgrouppolicygroupid;

	private List<String> postpolicies;

	private List<String> postpoliciespolicyidgrouppublish;
	
	private List<String> putpoliciespolicyid;
	
	private List<String> patchpoliciespolicyidgrouppolicygroupid;
	
	private List<String> getpolicies;
	
	private List<String> getpoliciespolicyid;
	
	private List<String> getpoliciesapikey;
	
	private List<String> getpoliciespolicyidpartnerpartnerid;
	
	private List<String> getpoliciesgrouppolicygroupid;
	
	private List<String> getpoliciesgroupall;
	
	private List<String> postpoliciesgroupsearch;
	
	private List<String> postpoliciessearch;
	
	private List<String> getpoliciesconfigkey;
	
	private List<String> postpoliciesgroupfiltervalues;
	
	private List<String> postpoliciesfiltervalues;
	
	private List<String> getactivegroupgroupname;

	private List<String> getpolicygroups;

	private List<String> getallpolicies;

	private List<String> patchdeactivatepolicy;

	private List<String> patchdeactivatepolicygroup;


	/**
	 * Spring Security 7 rejects duplicate roles in hasAnyRole, so every configured
	 * role list is replaced with a de-duplicated copy (first occurrence order kept).
	 */
	@PostConstruct
	public void removeDuplicateRoles() {
		for (Field field : AuthorizedRolesDto.class.getDeclaredFields()) {
			if (Modifier.isStatic(field.getModifiers()) || !List.class.isAssignableFrom(field.getType())) {
				continue;
			}
			try {
				field.setAccessible(true);
				List<?> roles = (List<?>) field.get(this);
				if (roles != null) {
					field.set(this, new ArrayList<>(new LinkedHashSet<>(roles)));
				}
			} catch (IllegalAccessException e) {
				throw new IllegalStateException("Unable to de-duplicate roles of field " + field.getName(), e);
			}
		}
	}

}
