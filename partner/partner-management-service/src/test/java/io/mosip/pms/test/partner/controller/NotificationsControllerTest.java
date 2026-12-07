/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.test.partner.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.mosip.pms.common.dto.DismissNotificationRequestDto;
import io.mosip.pms.common.dto.DismissNotificationResponseDto;
import io.mosip.pms.common.dto.NotificationsResponseDto;
import io.mosip.pms.common.dto.PageResponseV2Dto;
import io.mosip.pms.common.request.dto.RequestWrapperV2;
import io.mosip.pms.common.response.dto.ResponseWrapperV2;
import io.mosip.pms.partner.dto.NotificationsFilterDto;
import io.mosip.pms.partner.manager.dto.ApiKeyFilterDto;
import io.mosip.pms.partner.manager.dto.ApiKeyRequestSummaryDto;
import io.mosip.pms.partner.service.NotificationsService;
import io.mosip.pms.partner.service.impl.NotificationsServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@EnableWebMvc
public class NotificationsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    NotificationsService notificationsService;

    @Value("${mosip.pms.api.id.dismiss.notification.patch}")
    private String patchDismissNotificationId;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getNotificationsTest() throws Exception {
        Integer pageNo = 0;
        Integer pageSize = 4;
        NotificationsFilterDto filterDto = new NotificationsFilterDto();
        ResponseWrapperV2<PageResponseV2Dto<NotificationsResponseDto>> responseWrapper = new ResponseWrapperV2<>();

        Mockito.when(notificationsService.getNotifications(pageNo, pageSize, filterDto))
                .thenReturn(responseWrapper);
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/notifications")
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize))
                        .param("notificationStatus", "active")
                        .param("notificationType", "ROOT_CERT_EXPIRY")
                        .param("certificateId", "ABC")
                        .param("issuedBy", "abc")
                        .param("issuedTo", "abc")
                        .param("expiryDate", "2025-04-29T11:21:19.226Z")
                        .param("partnerDomain", "auth")
                        .param("createdFromDate", "2025-04-29T11:21:19.226Z")
                        .param("createdToDate", "2025-04-29T11:21:19.226Z")
                        .param("ftmId", "23")
                        .param("make", "make")
                        .param("model", "model")
                        .param("apiKeyName", "apiKeyName")
                        .param("policyName", "policyName")
                        .param("sbiId", "12345")
                        .param("sbiVersion", "1.0"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getNotificationsTest1() throws Exception {
        Integer pageNo = 0;
        Integer pageSize = 4;
        NotificationsFilterDto filterDto = new NotificationsFilterDto();
        ResponseWrapperV2<PageResponseV2Dto<NotificationsResponseDto>> responseWrapper = new ResponseWrapperV2<>();

        Mockito.when(notificationsService.getNotifications(pageNo, pageSize, filterDto))
                .thenReturn(responseWrapper);
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/notifications")
                        .param("pageNo", String.valueOf(pageNo))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getNotificationsTestWithMispLicenseKeyName() throws Exception {
        ResponseWrapperV2<PageResponseV2Dto<NotificationsResponseDto>> responseWrapper = new ResponseWrapperV2<>();
        Mockito.when(notificationsService.getNotifications(Mockito.anyInt(), Mockito.anyInt(), Mockito.any(NotificationsFilterDto.class)))
                .thenReturn(responseWrapper);
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/notifications")
                        .param("mispLicenseKeyName", "testKey"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getNotificationsTestWithMispPartnerId() throws Exception {
        ResponseWrapperV2<PageResponseV2Dto<NotificationsResponseDto>> responseWrapper = new ResponseWrapperV2<>();
        Mockito.when(notificationsService.getNotifications(Mockito.anyInt(), Mockito.anyInt(), Mockito.any(NotificationsFilterDto.class)))
                .thenReturn(responseWrapper);
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/notifications")
                        .param("mispPartnerId", "partner123"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void dismissNotificationTest() throws Exception {
        RequestWrapperV2<DismissNotificationRequestDto> requestWrapper = new RequestWrapperV2<>();
        requestWrapper.setId(patchDismissNotificationId);
        requestWrapper.setVersion("1.0");
        requestWrapper.setRequestTime(LocalDateTime.now());
        DismissNotificationRequestDto requestDto = new DismissNotificationRequestDto();
        requestDto.setNotificationStatus("DISMISSED");
        requestWrapper.setRequest(requestDto);

        ResponseWrapperV2<DismissNotificationResponseDto> responseWrapper = new ResponseWrapperV2<>();
        DismissNotificationResponseDto responseDto = new DismissNotificationResponseDto();
        responseWrapper.setResponse(responseDto);

        Mockito.when(notificationsService.dismissNotification("12345", requestDto))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/notifications/12345").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(requestWrapper))).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void getNotificationsWithVeryLargePageNoReturnsValidationError() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/v1/partnermanager/notifications")
                        .param("pageNo", "4567890908909")
                        .param("pageSize", "4")
                        .contentType(MediaType.APPLICATION_JSON_VALUE))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors[0].errorCode").value("PMS_PRT_360"))
                .andExpect(jsonPath("$.errors[0].message").value("Invalid Page No"));

        verify(notificationsService, never())
                .getNotifications(anyInt(), anyInt(), any(NotificationsFilterDto.class));
    }

    @Test
    @WithMockUser(roles = {"PARTNER_ADMIN"})
    public void dismissNotificationTest1() throws Exception {
        RequestWrapperV2<DismissNotificationRequestDto> requestWrapper = new RequestWrapperV2<>();
        DismissNotificationRequestDto requestDto = new DismissNotificationRequestDto();
        requestDto.setNotificationStatus("DISMISSED");
        requestWrapper.setRequest(requestDto);

        ResponseWrapperV2<DismissNotificationResponseDto> responseWrapper = new ResponseWrapperV2<>();
        DismissNotificationResponseDto responseDto = new DismissNotificationResponseDto();
        responseWrapper.setResponse(responseDto);

        Mockito.when(notificationsService.dismissNotification("12345", requestDto))
                .thenReturn(responseWrapper);

        mockMvc.perform(MockMvcRequestBuilders.patch("/v1/partnermanager/notifications/12345").with(csrf()).contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(requestWrapper))).andExpect(status().isOk());
    }
}
