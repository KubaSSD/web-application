package com.M2forU.M2forU.payment.service;

import com.M2forU.M2forU.payment.dto.CreatePaymentRequest;
import com.M2forU.M2forU.payment.dto.PaymentListResponse;
import com.M2forU.M2forU.payment.model.Payment;
import com.M2forU.M2forU.payment.repository.PaymentRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createPayment_ShouldSavePayment_WhenPropertyExists() {
        Long propertyId = 1L;
        CreatePaymentRequest request = new CreatePaymentRequest(
                new BigDecimal("1500.00"), LocalDate.now(), "RENT", false
        );
        Property property = new Property();
        property.setId(propertyId);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));

        APIResponseDto response = paymentService.createPayment(propertyId, request);

        assertEquals(HttpStatus.CREATED, response.getStatus());

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());
        Payment savedPayment = paymentCaptor.getValue();

        assertEquals(new BigDecimal("1500.00"), savedPayment.getAmount());
        assertEquals("RENT", savedPayment.getType());
        assertFalse(savedPayment.isPaid());
    }

    @Test
    void getPayments_ShouldCalculateTotalUnpaidCorrectly() {
        Long propertyId = 1L;

        Payment p1 = new Payment(1L, new BigDecimal("100.00"), LocalDate.now(), "WATER", false, new Property());
        Payment p2 = new Payment(2L, new BigDecimal("200.00"), LocalDate.now(), "GAS", false, new Property());
        Payment p3 = new Payment(3L, new BigDecimal("300.00"), LocalDate.now(), "RENT", true, new Property()); // Opłacony

        when(paymentRepository.findByPropertyIdOrderByDateDesc(propertyId)).thenReturn(List.of(p1, p2, p3));

        PaymentListResponse response = paymentService.getPayments(propertyId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(3, response.getPayments().size());
        // Oczekiwana suma zaległości: 100 + 200 = 300 (p3 jest opłacony)
        assertEquals(new BigDecimal("300.00"), response.getTotalUnpaid());
    }

    @Test
    void markAsPaid_ShouldUpdateStatus() {
        Long paymentId = 1L;
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setPaid(false);

        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        APIResponseDto response = paymentService.markAsPaid(paymentId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertTrue(payment.isPaid());
        verify(paymentRepository).save(payment);
    }

    @Test
    void deletePayment_ShouldRemovePayment() {
        Long paymentId = 1L;
        when(paymentRepository.existsById(paymentId)).thenReturn(true);

        APIResponseDto response = paymentService.deletePayment(paymentId);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(paymentRepository).deleteById(paymentId);
    }
}