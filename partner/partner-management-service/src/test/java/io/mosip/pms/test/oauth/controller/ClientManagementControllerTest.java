/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.test.oauth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.mosip.pms.common.dto.PageResponseV2Dto;
import io.mosip.pms.common.request.dto.RequestWrapper;
import io.mosip.pms.common.request.dto.RequestWrapperV2;
import io.mosip.pms.common.response.dto.ResponseWrapper;
import io.mosip.pms.common.response.dto.ResponseWrapperV2;
import io.mosip.pms.common.util.RequestValidator;
import io.mosip.pms.common.validator.InputValidator;
import io.mosip.pms.device.util.AuditUtil;
import io.mosip.pms.oauth.client.controller.ClientManagementController;
import io.mosip.pms.oauth.client.dto.*;
import io.mosip.pms.oauth.client.service.impl.ClientManagementServiceImpl;
import io.mosip.pms.partner.exception.PartnerServiceException;
import io.mosip.pms.partner.manager.constant.PartnerManageEnum;
import io.mosip.pms.partner.util.FeatureAvailabilityUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@RunWith(SpringRunner.class)
@SpringBootTest
public class ClientManagementControllerTest {

    @Autowired
    ClientManagementController clientManagementController;

    private MockMvc mockMvc;

    @MockitoBean
    private ClientManagementServiceImpl clientManagementService;

    @MockitoBean
    FeatureAvailabilityUtil featureAvailabilityUtil;

    @MockitoBean
    AuditUtil auditUtil;

    @MockitoBean
    private RequestValidator requestValidator;

    @MockitoBean
    private InputValidator inputValidator;

    Map<String, Object> public_key;

    @Autowired
    private ObjectMapper objectMapper;

    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {

        this.mockMvc = MockMvcBuilders.standaloneSetup(clientManagementController).build();

        public_key = new HashMap<>();
        public_key.put("kty","RSA");
        public_key.put("e","AQAB");
        public_key.put( "use", "sig");
        public_key.put(  "kid", "1bbdc9de-c24f-4801-b6b3-691ac07641af");
        public_key.put( "alg", "RS256");
        public_key.put(  "n","wXGQA574CU-WTWPILd4S3_1sJf0Yof0kwMeNctXc1thQo70Ljfn9f4igpRe7f8qNs_W6dLuLWemFhGJBQBQ7vvickECKNJfo_EzSD_yyPCg7k_AGbTWTkuoObHrpilwJGyKVSkOIujH_FqHIVkwkVXjWc25Lsb8Gq4nAHNQEqqgaYPLEi5evCR6S0FzcXTPuRh9zH-cM0Onjv4orrfYpEr61HcRp5MXL55b7yBoIYlXD8NfalcgdrWzp4VZHvQ8yT9G5eaf27XUn6ZBeBf7VnELcKFTyw1pK2wqoOxRBc8Y1wO6rEy8PlCU6wD-mbIzcjG1wUfnbgvJOM4A5G41quQ");

        // Inject the value of clientIdRegex using reflection
        Field field = ClientManagementController.class.getDeclaredField("clientIdRegex");
        field.setAccessible(true);
        field.set(clientManagementController, "^[a-zA-Z0-9_-]{1,100}$");
    }


    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOIDCClient() throws Exception {
        RequestWrapper<ClientDetailCreateRequestV2> requestWrapper = new RequestWrapper<>();
        ClientDetailCreateRequestV2 clientDetailCreateRequestV2 = new ClientDetailCreateRequestV2();
        Map<String, String> clientNameLangMap = new HashMap<>();
        clientNameLangMap.put("eng", "English Client Name");
        clientNameLangMap.put("fra", "French Client Name");
        clientNameLangMap.put("ara", "Arabic Client Name");

        clientDetailCreateRequestV2.setClientNameLangMap(clientNameLangMap);
        clientDetailCreateRequestV2.setName("Mock Name");
        clientDetailCreateRequestV2.setPolicyId("policy-id");
        clientDetailCreateRequestV2.setPublicKey(public_key);
        clientDetailCreateRequestV2.setAuthPartnerId("auth-partner-id");
        clientDetailCreateRequestV2.setLogoUri("https://example.com/logo.png");
        List<String> redirectUris = List.of("https://example.com/redirect1");
        clientDetailCreateRequestV2.setRedirectUris(redirectUris);
        List<String> grantTypes = Arrays.asList("authorization_code", "refresh_token");
        clientDetailCreateRequestV2.setGrantTypes(grantTypes);
        List<String> clientAuthMethods = List.of("private_key_jwt");
        clientDetailCreateRequestV2.setClientAuthMethods(clientAuthMethods);

        requestWrapper.setRequest(clientDetailCreateRequestV2);
        String requestJson = new ObjectMapper().writeValueAsString(requestWrapper);

        mockMvc.perform(MockMvcRequestBuilders.post("/oauth/client").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());

    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOAUTHClient() throws Exception {
        io.mosip.pms.common.request.dto.RequestWrapper<ClientDetailCreateRequestV2> requestWrapper = new RequestWrapper<>();
        requestWrapper.setId("42");
        requestWrapper.setMetadata("Metadata");
        requestWrapper.setRequest(new ClientDetailCreateRequestV2());
        requestWrapper.setRequesttime(null);
        requestWrapper.setVersion("1.0.2");
        String content = (new ObjectMapper()).writeValueAsString(requestWrapper);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/oauth/client")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);
        ResultActions actualPerformResult = MockMvcBuilders.standaloneSetup(clientManagementController)
                .build()
                .perform(requestBuilder);
        actualPerformResult.andExpect(MockMvcResultMatchers.status().is(400));
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOAUTHClient() throws Exception {
        RequestWrapper<ClientDetailUpdateRequestV2> requestWrapper = new RequestWrapper<>();
        requestWrapper.setRequesttime(LocalDateTime.now());
        ClientDetailUpdateRequestV2 clientDetailUpdateRequestV2 = new ClientDetailUpdateRequestV2();
        Map<String, String> clientNameLangMap = new HashMap<>();
        clientNameLangMap.put("eng", "English Client Name");
        clientNameLangMap.put("fra", "French Client Name");
        clientNameLangMap.put("ara", "Arabic Client Name");

        clientDetailUpdateRequestV2.setClientNameLangMap(clientNameLangMap);
        clientDetailUpdateRequestV2.setClientName("Mock Name");
        clientDetailUpdateRequestV2.setLogoUri("https://example.com/logo.png");
        clientDetailUpdateRequestV2.setStatus("ACTIVE");
        List<String> redirectUris = List.of("https://example.com/redirect1");
        clientDetailUpdateRequestV2.setRedirectUris(redirectUris);
        List<String> grantTypes = Arrays.asList("authorization_code", "refresh_token");
        clientDetailUpdateRequestV2.setGrantTypes(grantTypes);
        List<String> clientAuthMethods = List.of("private_key_jwt");
        clientDetailUpdateRequestV2.setClientAuthMethods(clientAuthMethods);
        requestWrapper.setRequest(clientDetailUpdateRequestV2);
        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        mockMvc.perform(MockMvcRequestBuilders.put("/oauth/client/123").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void updateOAUTHClientTest_InvalidClientId() throws Exception {
        RequestWrapper<ClientDetailUpdateRequestV2> requestWrapper = new RequestWrapper<>();
        requestWrapper.setRequesttime(LocalDateTime.now());
        ClientDetailUpdateRequestV2 clientDetailUpdateRequestV2 = new ClientDetailUpdateRequestV2();
        Map<String, String> clientNameLangMap = new HashMap<>();
        clientNameLangMap.put("eng", "English Client Name");
        clientNameLangMap.put("fra", "French Client Name");
        clientNameLangMap.put("ara", "Arabic Client Name");

        clientDetailUpdateRequestV2.setClientNameLangMap(clientNameLangMap);
        clientDetailUpdateRequestV2.setClientName("Mock Name");
        clientDetailUpdateRequestV2.setLogoUri("https://example.com/logo.png");
        clientDetailUpdateRequestV2.setStatus("ACTIVE");
        List<String> redirectUris = List.of("https://example.com/redirect1");
        clientDetailUpdateRequestV2.setRedirectUris(redirectUris);
        List<String> grantTypes = Arrays.asList("authorization_code", "refresh_token");
        clientDetailUpdateRequestV2.setGrantTypes(grantTypes);
        List<String> clientAuthMethods = List.of("private_key_jwt");
        clientDetailUpdateRequestV2.setClientAuthMethods(clientAuthMethods);
        requestWrapper.setRequest(clientDetailUpdateRequestV2);
        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        mockMvc.perform(MockMvcRequestBuilders.put("/oauth/client/123~1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void createClientTest() throws Exception {
        ClientDetailCreateRequest clientDetailCreateRequest = new ClientDetailCreateRequest();
        clientDetailCreateRequest.setName("Mock Name");
        clientDetailCreateRequest.setPolicyId("policy-id");
        clientDetailCreateRequest.setPublicKey(public_key);

        clientDetailCreateRequest.setAuthPartnerId("auth-partner-id");
        clientDetailCreateRequest.setLogoUri("https://example.com/logo.png");
        clientDetailCreateRequest.setRedirectUris(List.of("https://example.com/redirect1"));
        clientDetailCreateRequest.setGrantTypes(List.of("authorization_code", "refresh_token"));
        clientDetailCreateRequest.setClientAuthMethods(List.of("private_key_jwt"));

        RequestWrapper<ClientDetailCreateRequest> requestWrapper = new RequestWrapper<>();
        requestWrapper.setRequest(clientDetailCreateRequest);

        ClientDetailResponse responseDto = new ClientDetailResponse();
        responseDto.setClientId("clientID");

        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(auditUtil)
                .setAuditRequestDto((PartnerManageEnum) Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.when(clientManagementService.createOIDCClient(Mockito.any()))
                .thenReturn(responseDto);

        mockMvc.perform(MockMvcRequestBuilders.post("/oidc/client").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(requestWrapper)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void updateClientTest() throws Exception {

        ClientDetailUpdateRequest updateRequest = new ClientDetailUpdateRequest();
        updateRequest.setLogoUri("https://example.com/logo.png");
        updateRequest.setRedirectUris(List.of("https://example.com/redirect1"));
        updateRequest.setStatus("ACTIVE");
        updateRequest.setGrantTypes(List.of("authorization_code"));
        updateRequest.setClientName("Updated Client");
        updateRequest.setClientAuthMethods(List.of("private_key_jwt"));

        RequestWrapper<ClientDetailUpdateRequest> requestWrapper = new RequestWrapper<>();
        requestWrapper.setRequest(updateRequest);

        // Expected response
        ClientDetailResponse responseDto = new ClientDetailResponse();
        responseDto.setClientId("clientID");

        // Mock dependencies
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(auditUtil)
                .setAuditRequestDto((PartnerManageEnum) Mockito.any(), Mockito.any(), Mockito.any());
        when(clientManagementService.updateOIDCClient(any(),any())).thenReturn(responseDto);

        String requestJson = new ObjectMapper().writeValueAsString(requestWrapper);

        // Perform PUT request
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc/client/123").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void updateClientTest_InvalidClientId() throws Exception {

        ClientDetailUpdateRequest updateRequest = new ClientDetailUpdateRequest();
        updateRequest.setLogoUri("https://example.com/logo.png");
        updateRequest.setRedirectUris(List.of("https://example.com/redirect1"));
        updateRequest.setStatus("ACTIVE");
        updateRequest.setGrantTypes(List.of("authorization_code"));
        updateRequest.setClientName("Updated Client");
        updateRequest.setClientAuthMethods(List.of("private_key_jwt"));

        RequestWrapper<ClientDetailUpdateRequest> requestWrapper = new RequestWrapper<>();
        requestWrapper.setRequest(updateRequest);

        // Expected response
        ClientDetailResponse responseDto = new ClientDetailResponse();
        responseDto.setClientId("clientID");

        // Mock dependencies
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(auditUtil)
                .setAuditRequestDto((PartnerManageEnum) Mockito.any(), Mockito.any(), Mockito.any());
        when(clientManagementService.updateOIDCClient(any(),any())).thenReturn(responseDto);

        String requestJson = new ObjectMapper().writeValueAsString(requestWrapper);

        // Perform PUT request
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc/client/1~23").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void getOIDCClientTest() throws Exception {
        String clientId = "test-client-123";

        ClientDetail clientDetail = new ClientDetail();

        // Mock dependencies
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.when(clientManagementService.getClientDetails(clientId))
                .thenReturn(clientDetail);

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc/client/" + clientId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test ()
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testGetOAuthClient() throws Exception {
        io.mosip.pms.oauth.client.dto.ClientDetail clientDetail = new io.mosip.pms.oauth.client.dto.ClientDetail();
        clientDetail.setAcrValues(Collections.singletonList("Value"));
        clientDetail.setClaims(Collections.singletonList("Claims"));
        clientDetail.setClientAuthMethods(Collections.singletonList("Client Auth Methods"));
        clientDetail.setGrantTypes(Collections.singletonList("Grant Types"));
        clientDetail.setId("123");
        clientDetail.setLogoUri("Logo Uri");
        clientDetail.setName("Name");
        clientDetail.setPolicyId("123");
        clientDetail.setPublicKey("Public Key");
        clientDetail.setRedirectUris(Collections.singletonList("Redirect Uris"));
        clientDetail.setStatus("Status");

        when(clientManagementService.getClientDetails("123")).thenReturn(clientDetail);

        ResponseWrapper<io.mosip.pms.oauth.client.dto.ClientDetail> expectedResponse = new ResponseWrapper<>();
        expectedResponse.setResponse(clientDetail);

        ResponseWrapper<io.mosip.pms.oauth.client.dto.ClientDetail> actualResponse = clientManagementController.getOAuthClient("123");

        verify(clientManagementService).getClientDetails("123");
        assertEquals(expectedResponse.getClass(), actualResponse.getClass());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getPartnersClientsTest() throws Exception {
        String sortFieldName = "createdDateTime";
        String sortType = "desc";
        Integer pageNo = 0;
        Integer pageSize = 8;
        ClientFilterDto filterDto = new ClientFilterDto();
        ResponseWrapperV2<PageResponseV2Dto<ClientSummaryDto>> responseWrapper = new ResponseWrapperV2<>();
        PageResponseV2Dto<ClientSummaryDto> pageResponse = new PageResponseV2Dto<>();
        responseWrapper.setResponse(pageResponse);

        Mockito.when(clientManagementService.getPartnersClients(sortFieldName, sortType, pageNo, pageSize, filterDto))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.get("/oauth/client")
                        .param("sortFieldName", sortFieldName)
                        .param("sortType", sortType)
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize))
                        .param("partnerId", "123")
                        .param("orgName", "ABC")
                        .param("policyGroupName", "test")
                        .param("policyName", "test")
                        .param("clientName", "abc")
                        .param("status", "approved"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getPartnersClientsTest1() throws Exception {
        String sortFieldName = "createdDateTime";
        String sortType = "desc";
        Integer pageNo = 0;
        Integer pageSize = 8;
        ClientFilterDto filterDto = new ClientFilterDto();
        ResponseWrapperV2<PageResponseV2Dto<ClientSummaryDto>> responseWrapper = new ResponseWrapperV2<>();
        PageResponseV2Dto<ClientSummaryDto> pageResponse = new PageResponseV2Dto<>();
        responseWrapper.setResponse(pageResponse);

        Mockito.when(clientManagementService.getPartnersClients(sortFieldName, sortType, pageNo, pageSize, filterDto))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.get("/oauth/client")
                        .param("sortFieldName", sortFieldName)
                        .param("sortType", sortType)
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOIDCClientV2Valid() throws Exception {
        RequestWrapperV2<ClientDetailCreateRequestV3> requestWrapper = new RequestWrapperV2<>();
        ClientDetailCreateRequestV3 request = new ClientDetailCreateRequestV3();
        Map<String, String> clientNameLangMap = new HashMap<>();
        clientNameLangMap.put("eng", "OIDC Client V2");
        request.setClientNameLangMap(clientNameLangMap);
        request.setName("OIDC Client V2 Name");
        request.setPolicyId("policy-123");
        request.setPublicKey(public_key);
        request.setAuthPartnerId("auth-partner-123");
        request.setLogoUri("https://example.com/logo.png");
        request.setRedirectUris(List.of("https://example.com/redirect1"));
        request.setGrantTypes(List.of("authorization_code"));
        request.setClientAuthMethods(List.of("private_key_jwt"));
        AdditionalConfigDto additionalConfig = new AdditionalConfigDto();
        additionalConfig.setUserinfoResponseType("JSON");
        request.setAdditionalConfig(additionalConfig);
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");
        ClientDetailResponse mockResponse = new ClientDetailResponse();
        mockResponse.setClientId("oidc-client-v2-123");
        mockResponse.setStatus("ACTIVE");
        ResponseWrapperV2<ClientDetailResponse> responseWrapper = new ResponseWrapperV2<>();
        responseWrapper.setResponse(mockResponse);
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        Mockito.when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        Mockito.doNothing().when(inputValidator).validateRequestInput(anyString(), anyString());
        Mockito.when(clientManagementService.createOIDCClientV2(any(ClientDetailCreateRequestV3.class)))
                .thenReturn(responseWrapper);
        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.post("/oidc-clients").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
        verify(clientManagementService, times(1)).createOIDCClientV2(any(ClientDetailCreateRequestV3.class));
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOIDCClientV2InvalidPolicyId() throws Exception {
        RequestWrapperV2<ClientDetailCreateRequestV3> requestWrapper = new RequestWrapperV2<>();
        ClientDetailCreateRequestV3 request = new ClientDetailCreateRequestV3();
        request.setName("OIDC Client Invalid Policy");
        request.setPolicyId("");
        request.setPublicKey(public_key);
        request.setAuthPartnerId("auth-partner-789");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        Mockito.when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        Mockito.doThrow(new PartnerServiceException("INVALID_INPUT", "policyId cannot be empty"))
                .when(inputValidator).validateRequestInput(anyString(), eq(""));
        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.post("/oidc-clients").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOIDCClientV2NullRequest() throws Exception {
        RequestWrapperV2<ClientDetailCreateRequestV3> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setRequest(null);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");
        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.post("/oidc-clients").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testCreateOIDCClientV2WithValidationError() throws Exception {
        RequestWrapperV2<ClientDetailCreateRequestV3> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setId("mosip.pms.oidc.client.create");
        ClientDetailCreateRequestV3 request = new ClientDetailCreateRequestV3();
        request.setName("Test Client");
        request.setPolicyId("policy-123");
        request.setAuthPartnerId("auth-partner-123");
        request.setPublicKey(public_key);
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        ResponseWrapperV2<ClientDetailResponse> errorResponse = new ResponseWrapperV2<>();
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        Mockito.doReturn(Optional.of(errorResponse)).when(requestValidator).validate(anyString(), any());

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.post("/oidc-clients").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());

        verify(clientManagementService, times(0)).createOIDCClientV2(any());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getPartnersClientsV2TestwithFilters() throws Exception {
        String sortFieldName = "createdDateTime";
        String sortType = "desc";
        Integer pageNo = 0;
        Integer pageSize = 10;
        String partnerId = "partner-1";
        String orgName = "org-1";
        String policyGroupName = "policy-group-1";
        String policyName = "policy-1";
        String clientName = "client-1";
        String status = "ACTIVE";

        ResponseWrapperV2<PageResponseV2Dto<ClientSummaryDto>> responseWrapper = new ResponseWrapperV2<>();
        PageResponseV2Dto<ClientSummaryDto> pageResponse = new PageResponseV2Dto<>();
        responseWrapper.setResponse(pageResponse);

        when(clientManagementService.getPartnersClientsV2(eq(sortFieldName), eq(sortType), eq(pageNo), eq(pageSize), any(ClientFilterDto.class)))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc-clients")
                        .param("sortFieldName", sortFieldName)
                        .param("sortType", sortType)
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize))
                        .param("partnerId", partnerId)
                        .param("orgName", orgName)
                        .param("policyGroupName", policyGroupName)
                        .param("policyName", policyName)
                        .param("clientName", clientName)
                        .param("status", status))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getPartnersClientsV2TestwithoutFilters() throws Exception {
        String sortFieldName = "createdDateTime";
        String sortType = "desc";
        Integer pageNo = 0;
        Integer pageSize = 10;

        ResponseWrapperV2<PageResponseV2Dto<ClientSummaryDto>> responseWrapper = new ResponseWrapperV2<>();
        PageResponseV2Dto<ClientSummaryDto> pageResponse = new PageResponseV2Dto<>();
        responseWrapper.setResponse(pageResponse);

        when(clientManagementService.getPartnersClientsV2(eq(sortFieldName), eq(sortType), eq(pageNo), eq(pageSize), any(ClientFilterDto.class)))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc-clients")
                        .param("sortFieldName", sortFieldName)
                        .param("sortType", sortType)
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testGetOIDCClientV2Success() throws Exception {
        String clientId = "test-client-123";
        ResponseWrapperV2<ClientDetailV2> responseWrapper = new ResponseWrapperV2<>();
        ClientDetailV2 clientDetailV2 = new ClientDetailV2();
        clientDetailV2.setId(clientId);
        clientDetailV2.setName("Test Client");
        responseWrapper.setResponse(clientDetailV2);

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        when(clientManagementService.getOIDCClientV2(clientId)).thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc-clients/{clientId}", clientId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(clientManagementService, times(1)).getOIDCClientV2(clientId);
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testGetOIDCClientV2invalidClientId() throws Exception {
        String invalidClientId = "invalid~client~id";

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc-clients/{clientId}", invalidClientId)
                .accept(MediaType.APPLICATION_JSON));
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testGetOIDCClientV2featureDisabled() throws Exception {
        String clientId = "test-client-123";

        doThrow(new PartnerServiceException("PMS_OIDC_001", "OIDC client feature is not enabled"))
                .when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();

        mockMvc.perform(MockMvcRequestBuilders.get("/oidc-clients/{clientId}", clientId)
                .accept(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOIDCClientV2Success() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<ClientDetailUpdateRequestV3> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setId("mosip.pms.oidc.client.update");
        requestWrapper.setVersion("1.0");
        requestWrapper.setRequestTime(LocalDateTime.now());

        ClientDetailUpdateRequestV3 request = new ClientDetailUpdateRequestV3();
        request.setClientName("Updated Client Name");
        request.setLogoUri("https://example.com/logo.png");
        request.setRedirectUris(List.of("https://example.com/redirect"));
        request.setStatus("ACTIVE");
        request.setGrantTypes(List.of("authorization_code"));
        request.setClientAuthMethods(List.of("private_key_jwt"));
        requestWrapper.setRequest(request);

        ClientDetailResponse mockResponse = new ClientDetailResponse();
        mockResponse.setClientId(clientId);
        mockResponse.setStatus("ACTIVE");
        ResponseWrapperV2<ClientDetailResponse> responseWrapper = new ResponseWrapperV2<>();
        responseWrapper.setResponse(mockResponse);

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        doNothing().when(inputValidator).validateRequestInput(anyString(), anyString());
        when(clientManagementService.updateOIDCClientV2(eq(clientId), any(ClientDetailUpdateRequestV3.class)))
                .thenReturn(responseWrapper);

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(clientManagementService, times(1)).updateOIDCClientV2(eq(clientId), any(ClientDetailUpdateRequestV3.class));
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOIDCClientV2InvalidClientId() throws Exception {
        RequestWrapperV2<ClientDetailUpdateRequestV3> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setId("mosip.pms.oidc.client.update");
        ClientDetailUpdateRequestV3 request = new ClientDetailUpdateRequestV3();
        request.setClientName("Updated Client");
        request.setLogoUri("https://example.com/logo.png");
        request.setRedirectUris(List.of("https://example.com/redirect"));
        request.setStatus("ACTIVE");
        request.setGrantTypes(List.of("authorization_code"));
        request.setClientAuthMethods(List.of("private_key_jwt"));
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        Mockito.doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        Mockito.doReturn(Optional.empty()).when(requestValidator).validate(anyString(), any());

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        try {
            mockMvc.perform(MockMvcRequestBuilders.put("/oidc-clients/invalid~client@id").with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson));
            org.junit.Assert.fail("Expected PartnerServiceException for invalid clientId");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            org.junit.Assert.assertTrue("Expected PartnerServiceException as cause",
                    cause instanceof PartnerServiceException);
            org.junit.Assert.assertTrue("Unexpected error message: " + cause.getMessage(),
                    cause.getMessage().contains("Invalid input for 'clientId'"));
        }
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOIDCClientV2FeatureDisabled() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<ClientDetailUpdateRequestV3> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setId("mosip.pms.oidc.client.update");
        requestWrapper.setVersion("1.0");
        requestWrapper.setRequestTime(LocalDateTime.now());

        ClientDetailUpdateRequestV3 request = new ClientDetailUpdateRequestV3();
        request.setClientName("Updated Client");
        requestWrapper.setRequest(request);

        doThrow(new PartnerServiceException("PMS_OIDC_001", "OIDC client feature is not enabled"))
                .when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOIDCClientV2InvalidClientName() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<ClientDetailUpdateRequestV3> requestWrapper = new RequestWrapperV2<>();
        ClientDetailUpdateRequestV3 request = new ClientDetailUpdateRequestV3();
        request.setClientName("");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        doThrow(new PartnerServiceException("INVALID_INPUT", "clientName cannot be empty"))
                .when(inputValidator).validateRequestInput(eq("clientName"), eq(""));

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testUpdateOIDCClientV2ValidationFails() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<ClientDetailUpdateRequestV3> requestWrapper = new RequestWrapperV2<>();
        ClientDetailUpdateRequestV3 request = new ClientDetailUpdateRequestV3();
        request.setClientName("Updated Client");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        ResponseWrapperV2<ClientDetailResponse> validationErrorResponse = new ResponseWrapperV2<>();
        validationErrorResponse.setErrors(List.of());

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        doReturn(Optional.of(validationErrorResponse)).when(requestValidator).validate(anyString(), any());

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.put("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());

        verify(clientManagementService, times(0)).updateOIDCClientV2(anyString(), any());
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testDeactivateOIDCClientSuccess() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<DeactivateOidcClientRequestDto> requestWrapper = new RequestWrapperV2<>();
        DeactivateOidcClientRequestDto request = new DeactivateOidcClientRequestDto();
        request.setStatus("INACTIVE");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        ClientDetailResponse mockResponse = new ClientDetailResponse();
        mockResponse.setClientId(clientId);
        mockResponse.setStatus("INACTIVE");
        ResponseWrapperV2<ClientDetailResponse> responseWrapper = new ResponseWrapperV2<>();
        responseWrapper.setResponse(mockResponse);

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        doNothing().when(inputValidator).validateRequestInput(eq("status"), eq("INACTIVE"));
        when(clientManagementService.deactivateOIDCClient(eq(clientId), any(DeactivateOidcClientRequestDto.class)))
                .thenReturn(responseWrapper);

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.patch("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(clientManagementService, times(1)).deactivateOIDCClient(eq(clientId), any(DeactivateOidcClientRequestDto.class));
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testDeactivateOIDCClientInvalidClientId() throws Exception {
        String invalidClientId = "invalid~client~id";
        RequestWrapperV2<DeactivateOidcClientRequestDto> requestWrapper = new RequestWrapperV2<>();
        DeactivateOidcClientRequestDto request = new DeactivateOidcClientRequestDto();
        request.setStatus("INACTIVE");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.patch("/oidc-clients/{clientId}", invalidClientId).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson));
    }

    @Test
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testDeactivateOIDCClientValidationFails() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<DeactivateOidcClientRequestDto> requestWrapper = new RequestWrapperV2<>();
        DeactivateOidcClientRequestDto request = new DeactivateOidcClientRequestDto();
        request.setStatus("INACTIVE");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        ResponseWrapperV2<ClientDetailResponse> validationErrorResponse = new ResponseWrapperV2<>();
        validationErrorResponse.setErrors(List.of());

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        doReturn(Optional.of(validationErrorResponse)).when(requestValidator).validate(anyString(), any());

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.patch("/oidc-clients/{clientId}", clientId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(clientManagementService, times(0)).deactivateOIDCClient(anyString(), any());
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testDeactivateOIDCClientInvalidStatus() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<DeactivateOidcClientRequestDto> requestWrapper = new RequestWrapperV2<>();
        DeactivateOidcClientRequestDto request = new DeactivateOidcClientRequestDto();
        request.setStatus("");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        doNothing().when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();
        doNothing().when(featureAvailabilityUtil).validateOidcClientAdditionalInfoFeatureAvailable();
        when(requestValidator.validate(anyString(), any())).thenReturn(Optional.empty());
        doThrow(new PartnerServiceException("INVALID_INPUT", "status cannot be empty"))
                .when(inputValidator).validateRequestInput(eq("status"), eq(""));

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.patch("/oidc-clients/{clientId}", clientId).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson));
    }

    @Test(expected = Exception.class)
    @WithMockUser(roles = {"AUTH_PARTNER"})
    public void testDeactivateOIDCClientFeatureDisabled() throws Exception {
        String clientId = "test-client-123";
        RequestWrapperV2<DeactivateOidcClientRequestDto> requestWrapper = new RequestWrapperV2<>();
        DeactivateOidcClientRequestDto request = new DeactivateOidcClientRequestDto();
        request.setStatus("INACTIVE");
        requestWrapper.setRequest(request);
        requestWrapper.setRequestTime(LocalDateTime.now());
        requestWrapper.setVersion("1.0");

        doThrow(new PartnerServiceException("PMS_OIDC_001", "OIDC client feature is not enabled"))
                .when(featureAvailabilityUtil).validateOidcClientFeatureEnabled();

        String requestJson = objectMapper.writeValueAsString(requestWrapper);
        mockMvc.perform(MockMvcRequestBuilders.patch("/oidc-clients/{clientId}", clientId).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson));
    }
}