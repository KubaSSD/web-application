package com.M2forU.M2forU.payment.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.payment.dto.CreatePaymentRequest;
import com.M2forU.M2forU.payment.dto.PaymentDto;
import com.M2forU.M2forU.payment.dto.PaymentListResponse;
import com.M2forU.M2forU.payment.service.PaymentService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getPayments_ShouldReturnOkAndList() throws Exception {
        Long propertyId = 1L;
        PaymentDto paymentDto = PaymentDto.builder()
                .id(10L)
                .amount(new BigDecimal("500.00"))
                .type("RENT")
                .isPaid(false)
                .build();

        PaymentListResponse response = PaymentListResponse.builder()
                .status(HttpStatus.OK)
                .payments(List.of(paymentDto))
                .totalUnpaid(new BigDecimal("500.00"))
                .build();

        when(paymentService.getPayments(propertyId)).thenReturn(response);

        mockMvc.perform(get("/api/properties/{propertyId}/payments", propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUnpaid").value(500.00))
                .andExpect(jsonPath("$.payments[0].type").value("RENT"));
    }

    @Test
    void createPayment_ShouldReturnCreated() throws Exception {
        Long propertyId = 1L;
        CreatePaymentRequest request = new CreatePaymentRequest(
                new BigDecimal("100.00"), LocalDate.now(), "WATER", false
        );

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Payment created successfully")
                .build();

        when(paymentService.createPayment(eq(propertyId), any(CreatePaymentRequest.class)))
                .thenReturn(apiResponse);

        mockMvc.perform(post("/api/properties/{propertyId}/payments", propertyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Payment created successfully"));
    }

    @Test
    void markAsPaid_ShouldReturnOk() throws Exception {
        Long paymentId = 10L;
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Payment marked as paid")
                .build();

        when(paymentService.markAsPaid(paymentId)).thenReturn(apiResponse);

        mockMvc.perform(patch("/api/payments/{paymentId}/pay", paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Payment marked as paid"));
    }
}