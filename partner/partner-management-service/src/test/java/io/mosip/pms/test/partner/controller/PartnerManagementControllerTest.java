/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.test.partner.controller;

import org.springframework.test.context.TestExecutionListeners;
import io.mosip.pms.test.config.MockitoAnnotationsTestExecutionListener;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;

import io.mosip.pms.common.dto.PageResponseV2Dto;
import io.mosip.pms.common.dto.TrustCertificateSummaryDto;
import io.mosip.pms.common.request.dto.RequestWrapperV2;
import io.mosip.pms.common.response.dto.ResponseWrapperV2;
import io.mosip.pms.common.util.RequestValidator;
import io.mosip.pms.partner.manager.controller.PartnerManagementController;
import io.mosip.pms.partner.manager.dto.*;
import io.mosip.pms.partner.manager.service.impl.PartnerManagementServiceImpl;
import io.mosip.pms.partner.request.dto.BioExtractorsDto;
import io.mosip.pms.partner.request.dto.BioExtractorsRequestDto;
import io.mosip.pms.partner.request.dto.BioextractorConfigurationDeleteRequestDto;
import io.mosip.pms.partner.request.dto.BioextractorConfigurationRequestDto;
import io.mosip.pms.partner.request.dto.CredentialTypeRequestDto;
import io.mosip.pms.partner.request.dto.LinkPolicyGroupRequestDto;
import io.mosip.pms.partner.request.dto.LinkPolicyGroupResponseDto;
import io.mosip.pms.partner.response.dto.BioextractorConfigurationDetailDto;
import io.mosip.pms.partner.response.dto.BioextractorConfigurationResponseDto;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;


import io.mosip.pms.common.repository.AuthPolicyRepository;
import io.mosip.pms.common.repository.MispLicenseKeyRepository;
import io.mosip.pms.common.repository.PartnerPolicyRepository;
import io.mosip.pms.common.repository.PartnerPolicyRequestRepository;
import io.mosip.pms.common.repository.PartnerRepository;
import io.mosip.pms.common.repository.PolicyGroupRepository;
import io.mosip.pms.common.request.dto.RequestWrapper;
import io.mosip.pms.device.util.AuditUtil;
import io.mosip.pms.partner.manager.constant.PartnerManageEnum;
import io.mosip.pms.partner.manager.service.PartnerManagerService;
import io.mosip.pms.partner.request.dto.APIkeyStatusUpdateRequestDto;


@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@EnableWebMvc
@TestExecutionListeners(listeners = MockitoAnnotationsTestExecutionListener.class, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
public class PartnerManagementControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	PartnerManagerService partnerManagementService;


	@Autowired
	PartnerManagementController partnerManagementController;

	@Mock
	private MispLicenseKeyRepository misplKeyRepository;	
	
	@Mock
	PartnerPolicyRepository partnerPolicyRepository;

	@Mock
	PartnerRepository partnerRepository;
	
	@Mock
	PartnerPolicyRequestRepository partnerPolicyRequestRepository;
	
	@Mock
	PolicyGroupRepository policyGroupRepository;
	
	@Mock
	AuthPolicyRepository authPolicyRepository;
	
	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	@Qualifier("selfTokenRestTemplate")
	private RestTemplate restTemplate;
	
	@MockitoBean
	private AuditUtil audit;

	@MockitoBean
	RequestValidator requestValidator;
	
	@Before
	public void setUp() {
		Mockito.doNothing().when(audit).setAuditRequestDto(Mockito.any(PartnerManageEnum.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void partnerApiKeyToPolicyMappingsTest() throws Exception {
		String partnerID = "67899";
		String apiKeyId = "45678";

		PartnersPolicyMappingRequest partnersPolicyMappingRequest = new PartnersPolicyMappingRequest();
		partnersPolicyMappingRequest.setNewPolicyID("456789");
		partnersPolicyMappingRequest.setOldPolicyID("456789");
		RequestWrapper<PartnersPolicyMappingRequest> request = new RequestWrapper<PartnersPolicyMappingRequest>();
		request.setRequest(partnersPolicyMappingRequest);
		request.setId("mosip.partnermanagement.partners.policy.mapping");
		request.setVersion("1.0");
		request.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		request.setMetadata("{}");

		PartnersPolicyMappingResponse partnersPolicyMappingResponse = new PartnersPolicyMappingResponse();
		Mockito.when(partnerManagementService.updatePolicyAgainstApikey(partnersPolicyMappingRequest,partnerID,
				apiKeyId)).thenReturn(partnersPolicyMappingResponse);
		
		mockMvc.perform(put("/v1/partnermanager/partners/67899/apikey/45678/policies").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}
	
	
	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void activateDeactivateAuthEKYCPartnersTest() throws Exception {
		String partnerID = "67899";
		PartnersPolicyMappingResponse partnersPolicyMappingResponse = new PartnersPolicyMappingResponse();
		StatusRequestDto activateDeactivatePartnerRequest = new StatusRequestDto();
		activateDeactivatePartnerRequest.setStatus("Active");
		Mockito.when(
				partnerManagementService.activateDeactivateAuthEKYCPartner(partnerID, activateDeactivatePartnerRequest))
				.thenReturn(partnersPolicyMappingResponse);
		RequestWrapper<StatusRequestDto> request = new RequestWrapper<StatusRequestDto>();
		request.setRequest(activateDeactivatePartnerRequest);
		request.setId("mosip.partnermanagement.partners.policy.mapping");
		request.setVersion("1.0");
		request.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		request.setMetadata("{}");

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/12345").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(request))).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getAllAuthEKYCPartnersForThePolicyGroupTest() throws Exception {
		RetrievePartnerDetailsResponse retrievePartnerDetailsResponse = new RetrievePartnerDetailsResponse();
		Mockito.when(partnerManagementService.getAllAuthEKYCPartnersForThePolicyGroup(Optional.empty()))
				.thenReturn(retrievePartnerDetailsResponse);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners")).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getValidatPartnerAPIKeyPatternAndExpiryTest() throws Exception {
		String partnerID = "67899";
		String apiKeyId = "56789";
		PartnerAPIKeyToPolicyMappingsResponse partnerAPIKeyToPolicyMappingsResponse = new PartnerAPIKeyToPolicyMappingsResponse();
		Mockito.when(partnerManagementService.getPartnerAPIKeyToPolicyMapping(partnerID, apiKeyId))
				.thenReturn(partnerAPIKeyToPolicyMappingsResponse);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/67899/apikey/56789"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getAllPartnerAPIKeyRequestsAsReceivedByPartnerManagerTest() throws Exception {
		List<ApikeyRequests> apikeyRequests = new ArrayList<ApikeyRequests>();
		Mockito.when(partnerManagementService.getAllPartnerAPIKeyRequestsAsReceivedByPartnerManagers())
				.thenReturn(apikeyRequests);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/apikey"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getTheRequestForPartnerAPIKeyToPolicyMappingsForGivenRequestIdTest() throws Exception {
		String APIKeyReqID = "56789";
		ApikeyRequests apikeyRequests = new ApikeyRequests();
		Mockito.when(partnerManagementService.getTheRequestForPartnerAPIKeyToPolicyMappingsForGivenRequestId(APIKeyReqID))
				.thenReturn(apikeyRequests);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/apikey/56789"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void approveRejectPolicyMappings() throws JsonProcessingException, Exception{
		String mappingKey = "56789";
		StatusRequestDto requestDto = new StatusRequestDto();
		requestDto.setStatus("status");
		RequestWrapper<StatusRequestDto> request = new RequestWrapper<StatusRequestDto>();
		request.setRequest(requestDto);
		request.setId("mosip.partnermanagement.partners.policy.mapping");
		request.setVersion("1.0");
		request.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		request.setMetadata("{}");
		Mockito.when(partnerManagementService.approveRejectPartnerPolicyMapping(any(), any()))
				.thenReturn("Success");
		
		mockMvc.perform(MockMvcRequestBuilders.put("/v1/partnermanager/partners/policy/56789").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void activateDeactivatePartnerAPIKey() throws Exception {
		APIkeyStatusUpdateRequestDto requestDto = new APIkeyStatusUpdateRequestDto();
		requestDto.setLabel("label");
		requestDto.setStatus("status");
		RequestWrapper<APIkeyStatusUpdateRequestDto> request = new RequestWrapper<APIkeyStatusUpdateRequestDto>();
		request.setRequest(requestDto);
		request.setId("mosip.partnermanagement.partners.policy.mapping");
		request.setVersion("1.0");
		request.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		request.setMetadata("{}");
		Mockito.when(partnerManagementService.updateAPIKeyStatus("1234","456",requestDto))
				.thenReturn("Success");
		
		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/1234/policy/456/apiKey/status").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(request))).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test (expected = Exception.class)
	public void testGetPartnersDetails() {
		PartnerManagementController partnerManagementController = new PartnerManagementController();
		partnerManagementController.getPartnersDeatils(Optional.of("1234"));
	}

	@Test (expected = Exception.class)
	public void testApproveRejectPolicyMappings() {

		PartnerManagementController partnerManagementController = new PartnerManagementController();

		StatusRequestDto statusRequestDto = new StatusRequestDto();
		statusRequestDto.setStatus("Status");

		RequestWrapper<StatusRequestDto> requestWrapper = new RequestWrapper<>();
		requestWrapper.setId("mosip.partnermanagement.partners.policy.mapping");
		requestWrapper.setMetadata("{}");
		requestWrapper.setRequest(statusRequestDto);
		requestWrapper.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		requestWrapper.setVersion("1.0");
		partnerManagementController.approveRejectPolicyMappings(requestWrapper, "MappingKey");
	}

	@Test (expected = Exception.class)
	public void testApproveRejectPolicyMappings2() {

		PartnerManagementController partnerManagementController = new PartnerManagementController();

		StatusRequestDto statusRequestDto = new StatusRequestDto();
		statusRequestDto.setStatus("Status");
		RequestWrapper<StatusRequestDto> requestWrapper = (RequestWrapper<StatusRequestDto>) mock(RequestWrapper.class);
		when(requestWrapper.getId()).thenReturn("mosip.partnermanagement.partners.policy.mapping");
		when(requestWrapper.getVersion()).thenReturn("1.0");
		doNothing().when(requestWrapper).setId((String) any());
		doNothing().when(requestWrapper).setMetadata((Object) any());
		doNothing().when(requestWrapper).setRequest((StatusRequestDto) any());
		doNothing().when(requestWrapper).setRequesttime((LocalDateTime) any());
		doNothing().when(requestWrapper).setVersion((String) any());
		requestWrapper.setId("mosip.partnermanagement.partners.policy.mapping");
		requestWrapper.setMetadata("{}");
		requestWrapper.setRequest(statusRequestDto);
		requestWrapper.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		requestWrapper.setVersion("1.0");
		partnerManagementController.approveRejectPolicyMappings(requestWrapper, "MappingKey");
	}

	@Test
	public void testActivateDeactivatePartnerAPIKey() throws Exception {

		APIkeyStatusUpdateRequestDto apIkeyStatusUpdateRequestDto = new APIkeyStatusUpdateRequestDto();
		apIkeyStatusUpdateRequestDto.setLabel("Label");
		apIkeyStatusUpdateRequestDto.setStatus("Status");

		RequestWrapper<APIkeyStatusUpdateRequestDto> requestWrapper = new RequestWrapper<>();
		requestWrapper.setId("mosip.partnermanagement.partners.policy.mapping");
		requestWrapper.setMetadata("{}");
		requestWrapper.setRequest(apIkeyStatusUpdateRequestDto);
		requestWrapper.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		requestWrapper.setVersion("1.0");
		Mockito.when(partnerManagementService.updateAPIKeyStatus("1234","456",apIkeyStatusUpdateRequestDto))
				.thenReturn("Success");
		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/1234/policy/456/apiKey/status").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper))).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@SneakyThrows
	@Test (expected = Exception.class)
	public void testActivateDeactivatePartnerAPIKey2() {

		PartnerManagementController partnerManagementController = new PartnerManagementController();

		APIkeyStatusUpdateRequestDto apIkeyStatusUpdateRequestDto = new APIkeyStatusUpdateRequestDto();
		apIkeyStatusUpdateRequestDto.setLabel("Label");
		apIkeyStatusUpdateRequestDto.setStatus("Status");
		RequestWrapper<APIkeyStatusUpdateRequestDto> requestWrapper = (RequestWrapper<APIkeyStatusUpdateRequestDto>) mock(RequestWrapper.class);
		when(requestWrapper.getId()).thenReturn("id");
		when(requestWrapper.getVersion()).thenReturn("1.0");
		doNothing().when(requestWrapper).setId((String) any());
		doNothing().when(requestWrapper).setMetadata((Object) any());
		doNothing().when(requestWrapper).setRequest((APIkeyStatusUpdateRequestDto) any());
		doNothing().when(requestWrapper).setRequesttime((LocalDateTime) any());
		doNothing().when(requestWrapper).setVersion((String) any());
		requestWrapper.setId("mosip.partnermanagement.partners.policy.mapping");
		requestWrapper.setMetadata("{}");
		requestWrapper.setRequest(apIkeyStatusUpdateRequestDto);
		requestWrapper.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		requestWrapper.setVersion("1.0");
		Mockito.when(partnerManagementService.updateAPIKeyStatus("1234","456",apIkeyStatusUpdateRequestDto))
				.thenReturn("Success");

		partnerManagementController.activateDeactivatePartnerAPIKey("1234", "456", requestWrapper);

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/1234/policy/456/apiKey/status").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper))).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test (expected = Exception.class)
	public void testActivateDeactivatePartnerAPIKey3() {

		PartnerManagementController partnerManagementController = new PartnerManagementController();

		APIkeyStatusUpdateRequestDto apIkeyStatusUpdateRequestDto = new APIkeyStatusUpdateRequestDto();
		apIkeyStatusUpdateRequestDto.setLabel("Label");
		apIkeyStatusUpdateRequestDto.setStatus("Status");

		RequestWrapper<APIkeyStatusUpdateRequestDto> requestWrapper = new RequestWrapper<>();
		requestWrapper.setId("mosip.partnermanagement.partners.policy.mapping");
		requestWrapper.setMetadata("{}");
		requestWrapper.setRequest(apIkeyStatusUpdateRequestDto);
		requestWrapper.setRequesttime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		requestWrapper.setVersion("1.0");
		partnerManagementController.activateDeactivatePartnerAPIKey("123", "456", requestWrapper);

	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getPartnerDetailsTest() throws Exception {
		ResponseWrapperV2<PartnerDetailsV3Dto> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getPartnerDetails(anyString()))
				.thenReturn(responseWrapper);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners/{partnerId}", "samplePartnerId")
						.contentType(MediaType.APPLICATION_JSON))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getPartnerDetailsV2Test() throws Exception {
		ResponseWrapperV2<AdminPartnerDetailsDto> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getPartnerDetailsV2(anyString()))
				.thenReturn(responseWrapper);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners/v2/{partnerId}", "samplePartnerId")
						.contentType(MediaType.APPLICATION_JSON))
				.andExpect(MockMvcResultMatchers.status().isOk());

		Mockito.verify(partnerManagementService).getPartnerDetailsV2("samplePartnerId");
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAdminPartnersV2Test() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<PartnerSummaryV2Dto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAdminPartnersV2(any(), any(), any(), any(), any(PartnerFilterDto.class)))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners/v2?sortFieldName=createdDateTime&sortType=desc&pageSize=8&pageNo=0&" +
						"partnerId=abc&partnerType=Auth_Partner&orgName=ABC&emailAddress=abc&certificateUploadStatus=not_uploaded&policyGroupName=default&isActive=false"))
				.andExpect(MockMvcResultMatchers.status().isOk());

		Mockito.verify(partnerManagementService).getAdminPartnersV2(any(), any(), any(), any(), any(PartnerFilterDto.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnersTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		String pageNo = "0";
		Integer pageSize = 8;
		PartnerFilterDto partnerFilterDto = new PartnerFilterDto();
		partnerFilterDto.setPartnerId("abc");
		partnerFilterDto.setPartnerTypeCode("Auth_Partner");
		partnerFilterDto.setOrganizationName("ABC");
		partnerFilterDto.setEmailAddress("abc");
		partnerFilterDto.setCertificateUploadStatus("not_uploaded");
		partnerFilterDto.setPolicyGroupName("default");
		partnerFilterDto.setIsActive(false);
		ResponseWrapperV2<PageResponseV2Dto<PartnerSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAdminPartners(sortFieldName, sortType, 0, pageSize, partnerFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners?sortFieldName=createdDateTime&sortType=desc&pageSize=8&pageNo=0&" +
						"partnerId=abc&partnerType=Auth_Partner&orgName=ABC&emailAddress=abc&certificateUploadStatus=not_uploaded&policyGroupName=default&isActive=false"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartners_NoFiltersTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		PartnerFilterDto partnerFilterDto = new PartnerFilterDto();
		partnerFilterDto.setPartnerId("abc");
		partnerFilterDto.setPartnerTypeCode("Auth_Partner");
		partnerFilterDto.setOrganizationName("ABC");
		partnerFilterDto.setEmailAddress("abc");
		partnerFilterDto.setCertificateUploadStatus("not_uploaded");
		partnerFilterDto.setPolicyGroupName("default");
		partnerFilterDto.setIsActive(false);
		ResponseWrapperV2<PageResponseV2Dto<PartnerSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAdminPartners(sortFieldName, sortType, pageNo, pageSize, partnerFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners?sortFieldName=createdDateTime&sortType=desc&pageSize=8&pageNo=0&"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		ApiKeyFilterDto apiKeyFilterDto = new ApiKeyFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllApiKeyRequests(sortFieldName, sortType, pageNo, pageSize, apiKeyFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize))
						.param("partnerId", "123")
						.param("apiKeyLabel", "label")
						.param("orgName", "ABC")
						.param("status", "approved")
						.param("policyName", "policy name")
						.param("policyGroupName", "policy group"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequests_NoFiltersTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		ApiKeyFilterDto apiKeyFilterDto = new ApiKeyFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllApiKeyRequests(sortFieldName, sortType, pageNo, pageSize, apiKeyFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize)))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsV2Test() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		ApiKeyFilterDto apiKeyFilterDto = new ApiKeyFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryV2Dto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllApiKeyRequestsV2(sortFieldName, sortType, pageNo, pageSize, apiKeyFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys/v2")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize))
						.param("partnerId", "123")
						.param("apiKeyLabel", "label")
						.param("orgName", "ABC")
						.param("status", "approved")
						.param("policyName", "policy name")
						.param("policyGroupName", "policy group")
						.param("partnerType", "Auth_Partner"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsV2_NoFiltersTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		ApiKeyFilterDto apiKeyFilterDto = new ApiKeyFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryV2Dto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllApiKeyRequestsV2(sortFieldName, sortType, pageNo, pageSize, apiKeyFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys/v2")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize)))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}


	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnerPolicyRequestsTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		String partnerId = "123";
		String partnerComment = "Request details";
		String orgName = "ABC";
		String status = "approved";
		String policyId = "policy-123";
		String policyName = "Sample Policy";
		String policyGroupName = "Default Group";
		String partnerTypeCode = "Auth_Partner";
		String partnerType = "partnerType";
		PartnerPolicyRequestFilterDto partnerPolicyRequestFilterDto = new PartnerPolicyRequestFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<PartnerPolicyRequestSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllPartnerPolicyRequests(sortFieldName, sortType, pageNo, pageSize, partnerPolicyRequestFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize))
						.param("partnerId", partnerId)
						.param("partnerComment", partnerComment)
						.param("orgName", orgName)
						.param("status", status)
						.param("policyId", policyId)
						.param("policyName", policyName)
						.param("policyGroupName", policyGroupName)
						.param("partnerType", partnerType)
						.param("partnerTypeCode", partnerTypeCode))
				.andExpect(MockMvcResultMatchers.status().isOk());

		Mockito.when(partnerManagementService.getAllPartnerPolicyRequests(sortFieldName, sortType, pageNo, pageSize, partnerPolicyRequestFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize))
						.param("partnerId", partnerId)
						.param("partnerIdSearchType", "equals"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnerPolicyRequests_NoFiltersTest() throws Exception {
		String sortFieldName = "createdDateTime";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		String partnerId = "123";
		String partnerComment = "Request details";
		String orgName = "ABC";
		String status = "approved";
		String policyId = "policy-123";
		String policyName = "Sample Policy";
		String policyGroupName = "Default Group";
		String partnerTypeCode = "Auth_Partner";
		PartnerPolicyRequestFilterDto partnerPolicyRequestFilterDto = new PartnerPolicyRequestFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<PartnerPolicyRequestSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getAllPartnerPolicyRequests(sortFieldName, sortType, pageNo, pageSize, partnerPolicyRequestFilterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize)))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getCaCertificatesTest() throws Exception {
		String sortFieldName = "caCertificateType";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		TrustCertificateFilterDto filterDto = new TrustCertificateFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<TrustCertificateSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getTrustCertificates(sortFieldName, sortType, pageNo, pageSize, filterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/trust-chain-certificates")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize))
						.param("caCertificateType", "root")
						.param("certificateId", "123")
						.param("partnerDomain", "FTM")
						.param("expiryPeriod", "30")
						.param("issuedTo", "CA")
						.param("issuedBy", "CA"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getCaCertificates_NoFiltersTest() throws Exception {
		String sortFieldName = "caCertificateType";
		String sortType = "desc";
		Integer pageNo = 0;
		Integer pageSize = 8;
		TrustCertificateFilterDto filterDto = new TrustCertificateFilterDto();
		ResponseWrapperV2<PageResponseV2Dto<TrustCertificateSummaryDto>> responseWrapper = new ResponseWrapperV2<>();

		Mockito.when(partnerManagementService.getTrustCertificates(sortFieldName, sortType, pageNo, pageSize, filterDto))
				.thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/trust-chain-certificates")
						.param("sortFieldName", sortFieldName)
						.param("sortType", sortType)
						.param("pageNo", String.valueOf(pageNo))
						.param("pageSize", String.valueOf(pageSize)))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void downloadRootCertificateTest() throws Exception {
		ResponseWrapperV2<TrustCertificateResponseDto> responseWrapper = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.downloadTrustCertificates(anyString())).thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/trust-chain-certificates/{certificateId}/certificateFile", "123")
						.contentType(MediaType.APPLICATION_JSON))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void downloadRootCertificateTest_InvalidCertificateId() throws Exception {
		ResponseWrapperV2<TrustCertificateResponseDto> responseWrapper = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.downloadTrustCertificates(anyString())).thenReturn(responseWrapper);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/trust-chain-certificates/{certificateId}/certificateFile", "123_invalid")
						.contentType(MediaType.APPLICATION_JSON))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	private LinkPolicyGroupRequestDto getLinkPolicyGroupRequestDto() {
		LinkPolicyGroupRequestDto requestDto = new LinkPolicyGroupRequestDto();
		requestDto.setPolicyGroupId("group1");
		return requestDto;
	}

	private RequestWrapperV2<LinkPolicyGroupRequestDto> getRequestWrapper() {
		RequestWrapperV2<LinkPolicyGroupRequestDto> request = new RequestWrapperV2<>();
		request.setId("mosip.pms.link.policy.group.post");
		request.setVersion("1.0");
		request.setRequest(getLinkPolicyGroupRequestDto());
		return request;
	}

	private ResponseWrapperV2<LinkPolicyGroupResponseDto> getResponseWrapper() {
		ResponseWrapperV2<LinkPolicyGroupResponseDto> response = new ResponseWrapperV2<>();
		response.setId("mosip.pms.link.policy.group.post");
		response.setVersion("1.0");
		LinkPolicyGroupResponseDto responseDto = new LinkPolicyGroupResponseDto();
		responseDto.setPartnerId("123");
		responseDto.setPolicyGroupId("group1");
		responseDto.setPolicyGroupName("Default Group");
		response.setResponse(responseDto);
		return response;
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void linkPolicyGroupTest() throws Exception {
		ResponseWrapperV2<Object> errorResponseWrapper = new ResponseWrapperV2<>();
		Mockito.when(requestValidator.validate(any(), any())).thenReturn(Optional.of(errorResponseWrapper));
		Mockito.when(partnerManagementService.linkPolicyGroup(anyString(), any())).thenReturn(getResponseWrapper());
		mockMvc.perform(MockMvcRequestBuilders.post("/v1/partnermanager/123/policy-group").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(getRequestWrapper()))).andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void linkPolicyGroupTest_InvalidRequest() throws Exception {
		Mockito.when(requestValidator.validate(any(), any())).thenReturn(Optional.empty());
		Mockito.when(partnerManagementService.linkPolicyGroup(anyString(), any())).thenReturn(getResponseWrapper());
		mockMvc.perform(MockMvcRequestBuilders.post("/v1/partnermanager/123/policy-group").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(getRequestWrapper()))).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void updateAPIKeyExpiryTestValidationPresent() throws Exception {
		RequestWrapperV2<io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto> requestWrapper = new RequestWrapperV2<>();
		io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto requestDto = new io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto();
		requestDto.setExpiryDateTime(java.time.OffsetDateTime.now().plusDays(30));
		requestWrapper.setRequest(requestDto);

		ResponseWrapperV2<io.mosip.pms.partner.response.dto.APIKeyUpdateResponseDto> errorResponse = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.of(errorResponse)).when(requestValidator).validate(anyString(), any());

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/partner123/policies/policy456/api-keys/apiKeyName123").with(csrf())
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void updateAPIKeyExpiryTestSuccess() throws Exception {
		RequestWrapperV2<io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto> requestWrapper = new RequestWrapperV2<>();
		io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto requestDto = new io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto();
		requestDto.setExpiryDateTime(java.time.OffsetDateTime.now().plusDays(30));
		requestWrapper.setRequest(requestDto);

		ResponseWrapperV2<io.mosip.pms.partner.response.dto.APIKeyUpdateResponseDto> response = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.updateAPIKey(anyString(), anyString(), anyString(), any())).thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/partner123/policies/policy456/api-keys/apiKeyName123").with(csrf())
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void updateAPIKeyDeactivateTestSuccess() throws Exception {
		RequestWrapperV2<io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto> requestWrapper = new RequestWrapperV2<>();
		io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto requestDto = new io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto();
		requestDto.setStatus("De-active");
		requestWrapper.setRequest(requestDto);
		requestWrapper.setId("mosip.pms.update.api.key.patch");
		requestWrapper.setVersion("1.0");

		ResponseWrapperV2<io.mosip.pms.partner.response.dto.APIKeyUpdateResponseDto> response = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.updateAPIKey(anyString(), anyString(), anyString(), any())).thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/partner123/policies/policy456/api-keys/apiKeyName123").with(csrf())
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void updateAPIKeyBothFieldsTestSuccess() throws Exception {
		RequestWrapperV2<io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto> requestWrapper = new RequestWrapperV2<>();
		io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto requestDto = new io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto();
		requestDto.setStatus("De-active");
		requestDto.setExpiryDateTime(java.time.OffsetDateTime.now().plusDays(30));
		requestWrapper.setRequest(requestDto);

		ResponseWrapperV2<io.mosip.pms.partner.response.dto.APIKeyUpdateResponseDto> response = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.updateAPIKey(anyString(), anyString(), anyString(), any())).thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/partner123/policies/policy456/api-keys/apiKeyName123").with(csrf())
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"AUTH_PARTNER"})
	public void updateAPIKeyWithAuthPartnerRoleTest() throws Exception {
		RequestWrapperV2<io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto> requestWrapper = new RequestWrapperV2<>();
		io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto requestDto = new io.mosip.pms.partner.request.dto.APIKeyUpdateRequestDto();
		requestDto.setStatus("De-active");
		requestWrapper.setRequest(requestDto);

		ResponseWrapperV2<io.mosip.pms.partner.response.dto.APIKeyUpdateResponseDto> response = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.updateAPIKey(anyString(), anyString(), anyString(), any())).thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/partners/partner123/policies/policy456/api-keys/apiKeyName123").with(csrf())
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.content(objectMapper.writeValueAsString(requestWrapper)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnersWithVeryLargePageNoReturnsValidationError() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners")
						.param("pageNo", "4567890908909")
						.param("pageSize", "8")
						.contentType(MediaType.APPLICATION_JSON_VALUE))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
				.andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

		verify(partnerManagementService, never())
				.getAdminPartners(any(), any(), any(), any(), any(PartnerFilterDto.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnerPolicyRequestsWithVeryLargePageNoReturnsValidationError() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests")
						.param("pageNo", "4567890908909")
						.param("pageSize", "8")
						.contentType(MediaType.APPLICATION_JSON_VALUE))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
				.andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

		verify(partnerManagementService, never())
				.getAllPartnerPolicyRequests(any(), any(), any(), any(), any());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsWithVeryLargePageNoReturnsValidationError() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys")
						.param("pageNo", "4567890908909")
						.param("pageSize", "8")
						.contentType(MediaType.APPLICATION_JSON_VALUE))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
				.andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

		verify(partnerManagementService, never())
				.getAllApiKeyRequests(any(), any(), any(), any(), any());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsV2WithVeryLargePageNoReturnsValidationError() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys/v2")
						.param("pageNo", "4567890908909")
						.param("pageSize", "8")
						.contentType(MediaType.APPLICATION_JSON_VALUE))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
				.andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

		verify(partnerManagementService, never())
				.getAllApiKeyRequestsV2(any(), any(), any(), any(), any());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurationsWithVeryLargePageNoReturnsValidationError() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations")
						.param("pageNo", "4567890908909")
						.param("pageSize", "8")
						.contentType(MediaType.APPLICATION_JSON_VALUE))

				.andExpect(status().isOk())
				.andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
				.andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

		verify(partnerManagementService, never())
				.getBioextractorConfigurations(any(), any(), any(), any(), any());
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getPartnersDeatilsTest() throws Exception {
		PartnerDetailsResponse partnerDetailsResponse = new PartnerDetailsResponse();
		Mockito.when(partnerManagementService.getPartners(any())).thenReturn(partnerDetailsResponse);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/v2")
				.param("partnerType", "Auth_Partner"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getPartnersDeatilsTestWithoutPartnerType() throws Exception {
		PartnerDetailsResponse partnerDetailsResponse = new PartnerDetailsResponse();
		Mockito.when(partnerManagementService.getPartners(Optional.empty())).thenReturn(partnerDetailsResponse);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/v2"))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getPartnersDeatilsTestResponseValidation() throws Exception {
		PartnerDetailsResponse partnerDetailsResponse = new PartnerDetailsResponse();
		Mockito.when(partnerManagementService.getPartners(Optional.of("Auth_Partner"))).thenReturn(partnerDetailsResponse);
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partners/v2")
				.param("partnerType", "Auth_Partner"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.id").value("mosip.partnermanagement.partners.retrieve"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.version").value("1.0"));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void createBioextractorConfigurationSuccessTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationResponseDto> responseWrapper = new ResponseWrapperV2<>();
		BioextractorConfigurationResponseDto responseDto = new BioextractorConfigurationResponseDto();
		responseDto.setId("123456");
		responseDto.setStatus("SUCCESS");
		responseWrapper.setResponse(responseDto);

		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.createBioextractorConfiguration(any())).thenReturn(responseWrapper);

		mockMvc.perform(post("/v1/partnermanager/bio-extractor-configurations").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(buildBioextractorConfigRequestWrapper())))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void createBioextractorConfiguration_invalidProviderName_shouldReturnInvalidInputError() throws Exception {
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());

		RequestWrapperV2<BioextractorConfigurationRequestDto> wrapper = buildBioextractorConfigRequestWrapper();
		wrapper.getRequest().setBioextractorProviderName("Provider<Bad>");

		mockMvc.perform(post("/v1/partnermanager/bio-extractor-configurations").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(wrapper)))
				.andExpect(status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].errorCode").value("PMS_REQUEST_ERROR_007"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].message").value(org.hamcrest.Matchers.containsString("bioextractorProviderName")));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void createBioextractorConfigurationValidationFailTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationResponseDto> errorWrapper = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.of(errorWrapper)).when(requestValidator).validate(anyString(), any());

		mockMvc.perform(post("/v1/partnermanager/bio-extractor-configurations").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(buildBioextractorConfigRequestWrapper())))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurationsSuccessTest() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<BioextractorConfigurationDetailDto>> responseWrapper = new ResponseWrapperV2<>();
		BioextractorConfigurationDetailDto dto = new BioextractorConfigurationDetailDto();
		dto.setId("cfg-id-1");
		dto.setConfigName("config-one");
		dto.setBioextractorProviderName("provider-a");
		dto.setBioextractorProviderVersion("1.0");
		dto.setBioModality("face");
		PageResponseV2Dto<BioextractorConfigurationDetailDto> pageResponse = new PageResponseV2Dto<>();
		pageResponse.setData(Collections.singletonList(dto));
		pageResponse.setPageNo(0);
		pageResponse.setPageSize(8);
		pageResponse.setTotalResults(1L);
		responseWrapper.setResponse(pageResponse);

		Mockito.when(partnerManagementService.getBioextractorConfigurations(any(), any(), any(), any(), any(BioextractorConfigurationFilterDto.class)))
				.thenReturn(responseWrapper);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations")
						.param("sortFieldName", "createdDateTime")
						.param("sortType", "desc")
						.param("pageNo", "0")
						.param("pageSize", "8")
						.param("configName", "config")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1))
				.getBioextractorConfigurations(any(), any(), any(), any(), any(BioextractorConfigurationFilterDto.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurationByIdSuccessTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationDetailDto> responseWrapper = new ResponseWrapperV2<>();
		BioextractorConfigurationDetailDto dto = new BioextractorConfigurationDetailDto();
		dto.setConfigName("config-one");
		dto.setBioextractorProviderName("provider-a");
		dto.setBioextractorProviderVersion("1.0");
		dto.setBioModality("face");
		responseWrapper.setResponse(dto);
		Mockito.when(partnerManagementService.getBioextractorConfigurationById("cfg-id-1"))
				.thenReturn(responseWrapper);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations/{bioExtractorConfigurationId}", "cfg-id-1")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).getBioextractorConfigurationById("cfg-id-1");
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurationByIdErrorResponseTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationDetailDto> errorWrapper = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getBioextractorConfigurationById("missing-id"))
				.thenReturn(errorWrapper);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations/{bioExtractorConfigurationId}", "missing-id")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).getBioextractorConfigurationById("missing-id");
	}

	@Test
	@WithMockUser(roles = {"PARTNERMANAGER"})
	public void getBioextractorConfigurationByIdWithPartnerManagerRoleTest() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations/{bioExtractorConfigurationId}", "cfg-id-1")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, never()).getBioextractorConfigurationById(anyString());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void deleteBioextractorConfigurationSuccessTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationResponseDto> responseWrapper = new ResponseWrapperV2<>();
		BioextractorConfigurationResponseDto responseDto = new BioextractorConfigurationResponseDto();
		responseDto.setId("cfg-id-1");
		responseDto.setStatus("Bio Extractor configuration deleted successfully.");
		responseWrapper.setResponse(responseDto);
		
		Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());
		Mockito.when(partnerManagementService.deleteBioextractorConfiguration(anyString(), any())).thenReturn(responseWrapper);
		
		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/bio-extractor-configurations/{bioExtractorConfigurationId}", "cfg-id-1").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(buildBioextractorConfigDeleteRequestWrapper())))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).deleteBioextractorConfiguration(eq("cfg-id-1"), any());
	}
	
	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void deleteBioextractorConfigurationValidationFailTest() throws Exception {
		ResponseWrapperV2<BioextractorConfigurationResponseDto> errorWrapper = new ResponseWrapperV2<>();
		Mockito.doReturn(Optional.of(errorWrapper)).when(requestValidator).validate(anyString(), any());
		
		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/bio-extractor-configurations/{bioExtractorConfigurationId}", "cfg-id-1").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(buildBioextractorConfigDeleteRequestWrapper())))
				.andExpect(status().isOk());
		verify(partnerManagementService, never()).deleteBioextractorConfiguration(anyString(), any());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getPartnerPolicyRequestBioExtractorsTest() throws Exception {
		Mockito.when(partnerManagementService.getPartnerPolicyRequestBioExtractors("req-1"))
				.thenReturn(new io.mosip.pms.partner.response.dto.BioExtractorsResponseWrapperV2());

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests/{requestId}/bio-extractors-request", "req-1")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).getPartnerPolicyRequestBioExtractors("req-1");
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getPartnerPolicyRequestCredentialTypesTest() throws Exception {
		Mockito.when(partnerManagementService.getPartnerPolicyRequestCredentialTypes("req-1"))
				.thenReturn(new io.mosip.pms.partner.response.dto.CredentialTypesResponseWrapperV2());

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests/{requestId}/credential-types-request", "req-1")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).getPartnerPolicyRequestCredentialTypes("req-1");
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void submitCredentialTypesRequestTest() throws Exception {
		Mockito.when(partnerManagementService.submitCredentialTypesRequest(eq("req-1"), any(CredentialTypeRequestDto.class)))
				.thenReturn("ok");
		mockMvc.perform(post("/v1/partnermanager/partner-policy-requests/{requestId}/credential-types-request", "req-1").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(createSubmitCredentialTypesRequest())))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).submitCredentialTypesRequest(eq("req-1"), any(CredentialTypeRequestDto.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurations_withoutOptionalFilters_coversNullBranches() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<BioextractorConfigurationDetailDto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getBioextractorConfigurations(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations")
						.param("sortFieldName", "cr_dtimes")
						.param("sortType", "desc")
						.param("pageNo", "0")
						.param("pageSize", "10")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAdminPartners_withStatusParam_coversStatusBranch() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<PartnerSummaryDto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getAdminPartners(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/admin-partners")
						.param("pageNo", "0")
						.param("pageSize", "8")
						.param("status", "active")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnerPolicyRequests_withPartnerIdSearchType_coversBranch() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<PartnerPolicyRequestSummaryDto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getAllPartnerPolicyRequests(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-policy-requests")
						.param("pageNo", "0")
						.param("pageSize", "10")
						.param("partnerId", "p1")
						.param("partnerIdSearchType", "equals")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllPartnerPolicyRequests_withNullPartnerIdSearchType_coversElseBranch() {
		ResponseWrapperV2<PageResponseV2Dto<PartnerPolicyRequestSummaryDto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getAllPartnerPolicyRequests(any(), any(), any(), any(), any()))
				.thenReturn(response);

		ResponseWrapperV2<PageResponseV2Dto<PartnerPolicyRequestSummaryDto>> actual =
				partnerManagementController.getAllPartnerPolicyRequests(
						null, null, "0", 10,
						"p1", null,
						null, null, null, null, null, null, null
				);
		org.junit.Assert.assertNotNull(actual);
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsV2_withBlankPartnerType_coversBlankBranch() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryV2Dto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getAllApiKeyRequestsV2(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys/v2")
						.param("pageNo", "0")
						.param("pageSize", "10")
						.param("partnerType", " ")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getAllApiKeyRequestsV2_withPartnerTypeAndExpiryPeriod_coversBranches() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<ApiKeyRequestSummaryV2Dto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getAllApiKeyRequestsV2(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/partner-api-keys/v2")
						.param("pageNo", "0")
						.param("pageSize", "10")
						.param("partnerType", "Auth_Partner")
						.param("expiryPeriod", "10")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void submitBioExtractorsRequestTest() throws Exception {
		when(partnerManagementService.submitBioExtractorsRequest(eq("req-1"), any(BioExtractorsRequestDto.class)))
				.thenReturn("Bio extract request submitted successfully.");
		mockMvc.perform(post("/v1/partnermanager/partner-policy-requests/req-1/bio-extractors-request").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(createSubmitBioExtractorsRequest())))
				.andExpect(status().isOk());
		verify(partnerManagementService, times(1)).submitBioExtractorsRequest(eq("req-1"), any(BioExtractorsRequestDto.class));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void submitBioExtractorsRequest_withInvalidExtractorProvider_shouldReturnInvalidInputError() throws Exception {
		RequestWrapperV2<BioExtractorsRequestDto> wrapper = createSubmitBioExtractorsRequest();
		wrapper.getRequest().getExtractors().get(0).setExtractorProvider("Provider<Bad>");

		mockMvc.perform(post("/v1/partnermanager/partner-policy-requests/req-1/bio-extractors-request").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(wrapper)))
				.andExpect(status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].errorCode").value("PMS_REQUEST_ERROR_007"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].message")
						.value(org.hamcrest.Matchers.containsString("extractorProvider")));
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void submitBioExtractorsRequest_withNullExtractorEntry_shouldReturnBadRequest() throws Exception {
		RequestWrapperV2<BioExtractorsRequestDto> wrapper = createSubmitBioExtractorsRequest();
		List<BioExtractorsDto> extractors = new ArrayList<>();
		extractors.add(null);
		wrapper.getRequest().setExtractors(extractors);

		mockMvc.perform(post("/v1/partnermanager/partner-policy-requests/req-1/bio-extractors-request").with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(wrapper)))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors").isNotEmpty());
	}

	private RequestWrapperV2<BioExtractorsRequestDto> createSubmitBioExtractorsRequest() {
		RequestWrapperV2<BioExtractorsRequestDto> request = new RequestWrapperV2<>();
		request.setRequest(getBioExtractorsRequestInput());
		request.setId("mosip.pms.partners.bioextractors.request.post");
		request.setVersion("1.0");
		request.setRequestTime(ZonedDateTime.now(ZoneOffset.UTC).toLocalDateTime());
		return request;
	}

	private BioExtractorsRequestDto getBioExtractorsRequestInput() {
		BioExtractorsRequestDto request = new BioExtractorsRequestDto();
		BioExtractorsDto dto = new BioExtractorsDto();
		dto.setAttributeName("face");
		dto.setBiometric("face");
		dto.setExtractorProvider("t5");
		dto.setExtractorProviderVersion("1.1");
		request.setExtractors(List.of(dto));
		return request;
	}

	@Test
	@WithMockUser(roles = {"PARTNER_ADMIN"})
	public void getBioextractorConfigurations_withProviderFilters_coversProviderBranches() throws Exception {
		ResponseWrapperV2<PageResponseV2Dto<BioextractorConfigurationDetailDto>> response = new ResponseWrapperV2<>();
		Mockito.when(partnerManagementService.getBioextractorConfigurations(any(), any(), any(), any(), any()))
				.thenReturn(response);

		mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/bio-extractor-configurations")
						.param("sortFieldName", "cr_dtimes")
						.param("sortType", "desc")
						.param("pageNo", "0")
						.param("pageSize", "10")
						.param("bioextractorProviderName", "ProviderA")
						.param("bioextractorProviderVersion", "1.0")
						.param("bioModality", "face")
						.contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk());
	}

	private RequestWrapperV2<BioextractorConfigurationRequestDto> buildBioextractorConfigRequestWrapper() {
		RequestWrapperV2<BioextractorConfigurationRequestDto> wrapper = new RequestWrapperV2<>();
		wrapper.setId("mosip.pms.bioextractor.configurations.post");
		wrapper.setVersion("1.0");
		wrapper.setRequestTime(LocalDateTime.now());
		BioextractorConfigurationRequestDto req = new BioextractorConfigurationRequestDto();
		req.setConfigName("testConfig");
		req.setBioextractorProviderName("ProviderA");
		req.setBioextractorProviderVersion("1.0");
		req.setBioModality("face");
		wrapper.setRequest(req);
		return wrapper;
	}
	
	private RequestWrapperV2<BioextractorConfigurationDeleteRequestDto> buildBioextractorConfigDeleteRequestWrapper() {
		RequestWrapperV2<BioextractorConfigurationDeleteRequestDto> wrapper = new RequestWrapperV2<>();
		wrapper.setId("mosip.pms.bioextractor.configuration.delete.patch");
		wrapper.setVersion("1.0");
		wrapper.setRequestTime(LocalDateTime.now());
		BioextractorConfigurationDeleteRequestDto req = new BioextractorConfigurationDeleteRequestDto();
		req.setStatus("DELETED");
		wrapper.setRequest(req);
		return wrapper;
	}

	private RequestWrapperV2<CredentialTypeRequestDto> createSubmitCredentialTypesRequest() {
		RequestWrapperV2<CredentialTypeRequestDto> request = new RequestWrapperV2<>();
		CredentialTypeRequestDto requestDto = new CredentialTypeRequestDto();
		requestDto.setCredentialType("auth");
		request.setRequest(requestDto);
		return request;
	}
}
