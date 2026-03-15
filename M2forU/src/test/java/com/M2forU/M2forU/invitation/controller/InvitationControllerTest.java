package com.M2forU.M2forU.invitation.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.invitation.dto.InvitationDto;
import com.M2forU.M2forU.invitation.dto.InvitationListResponse;
import com.M2forU.M2forU.invitation.dto.InvitationRequest;
import com.M2forU.M2forU.invitation.service.InvitationService;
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
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvitationController.class)
@AutoConfigureMockMvc(addFilters = false)
class InvitationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvitationService invitationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void applyForRental_ShouldReturnOk() throws Exception {
        InvitationRequest request = new InvitationRequest(1L);
        String userEmail = "tenant@example.com";

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Zgłoszenie wysłane")
                .build();

        when(invitationService.applyForRental(any(InvitationRequest.class), eq(userEmail)))
                .thenReturn(apiResponse);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(post("/api/invitations/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Zgłoszenie wysłane"));
    }

    @Test
    void getInvitationsForProperty_ShouldReturnList() throws Exception {
        Long propertyId = 1L;
        String userEmail = "owner@example.com";

        InvitationDto dto = InvitationDto.builder()
                .id(10L)
                .firstName("Jan")
                .lastName("Kowalski")
                .phoneNumber("123456789")
                .sentAt(LocalDateTime.now())
                .build();

        InvitationListResponse response = InvitationListResponse.builder()
                .status(HttpStatus.OK)
                .invitations(List.of(dto))
                .build();

        when(invitationService.getInvitationsForProperty(propertyId, userEmail))
                .thenReturn(response);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(get("/api/invitations/property/{propertyId}", propertyId)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invitations[0].firstName").value("Jan"))
                .andExpect(jsonPath("$.invitations[0].phoneNumber").value("123456789"));
    }

    @Test
    void acceptInvitation_ShouldReturnOk() throws Exception {
        Long invitationId = 10L;
        String userEmail = "owner@example.com";

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Zaakceptowano")
                .build();

        when(invitationService.acceptInvitation(invitationId, userEmail))
                .thenReturn(apiResponse);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(patch("/api/invitations/{invitationId}/accept", invitationId)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Zaakceptowano"));
    }

    @Test
    void rejectInvitation_ShouldReturnOk() throws Exception {
        Long invitationId = 10L;
        String userEmail = "owner@example.com";

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Odrzucono")
                .build();

        when(invitationService.rejectInvitation(invitationId, userEmail))
                .thenReturn(apiResponse);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(patch("/api/invitations/{invitationId}/reject", invitationId)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Odrzucono"));
    }
}