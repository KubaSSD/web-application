package com.M2forU.M2forU.alert.controller;

import com.M2forU.M2forU.alert.dto.AlertDto;
import com.M2forU.M2forU.alert.dto.AlertListResponse;
import com.M2forU.M2forU.alert.dto.CreateAlertRequest;
import com.M2forU.M2forU.alert.model.AlertStatus;
import com.M2forU.M2forU.alert.service.AlertService;
import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlertController.class)
@AutoConfigureMockMvc(addFilters = false)
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AlertService alertService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getPropertyAlerts_ShouldReturnOkAndList() throws Exception {
        Long propertyId = 1L;
        AlertDto alertDto = AlertDto.builder().id(10L).title("Test Alert").status(AlertStatus.NEW).build();
        AlertListResponse response = AlertListResponse.builder()
                .status(HttpStatus.OK)
                .alerts(List.of(alertDto))
                .build();

        when(alertService.getAlerts(propertyId)).thenReturn(response);

        mockMvc.perform(get("/api/properties/{propertyId}/alerts", propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.alerts[0].title").value("Test Alert"));
    }

    @Test
    void createAlert_ShouldReturnCreated() throws Exception {
        Long propertyId = 1L;
        CreateAlertRequest request = new CreateAlertRequest("Awaria", "Opis");
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Alert reported successfully")
                .build();

        when(alertService.createAlert(eq(propertyId), any(CreateAlertRequest.class))).thenReturn(apiResponse);

        mockMvc.perform(post("/api/properties/{propertyId}/alerts", propertyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Alert reported successfully"));
    }

    @Test
    void updateStatus_ShouldReturnOk() throws Exception {
        Long alertId = 10L;
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Alert status updated")
                .build();

        when(alertService.updateAlertStatus(alertId, AlertStatus.RESOLVED)).thenReturn(apiResponse);

        mockMvc.perform(patch("/api/alerts/{alertId}/status", alertId)
                        .param("status", "RESOLVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Alert status updated"));
    }
}