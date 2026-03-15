package com.M2forU.M2forU.payment.controller;

import com.M2forU.M2forU.payment.dto.CreatePaymentRequest;
import com.M2forU.M2forU.payment.dto.PaymentListResponse;
import com.M2forU.M2forU.payment.dto.PaymentSummaryDto;
import com.M2forU.M2forU.payment.service.PaymentService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Zwraca listę płatności wraz z obliczoną sumą zaległości dla danej nieruchomości
    @GetMapping("/properties/{propertyId}/payments")
    public ResponseEntity<PaymentListResponse> getPayments(@PathVariable Long propertyId) {
        PaymentListResponse response = paymentService.getPayments(propertyId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PostMapping("/properties/{propertyId}/payments")
    public ResponseEntity<APIResponseDto> createPayment(
            @PathVariable Long propertyId,
            @RequestBody CreatePaymentRequest request
    ) {
        APIResponseDto response = paymentService.createPayment(propertyId, request);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PutMapping("/payments/{paymentId}")
    public ResponseEntity<APIResponseDto> updatePayment(
            @PathVariable Long paymentId,
            @RequestBody CreatePaymentRequest request
    ) {
        APIResponseDto response = paymentService.updatePayment(paymentId, request);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Endpoint dedykowany do szybkiego oznaczania rachunku jako opłacony
    @PatchMapping("/payments/{paymentId}/pay")
    public ResponseEntity<APIResponseDto> markAsPaid(@PathVariable Long paymentId) {
        APIResponseDto response = paymentService.markAsPaid(paymentId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @DeleteMapping("/payments/{paymentId}")
    public ResponseEntity<APIResponseDto> deletePayment(@PathVariable Long paymentId) {
        APIResponseDto response = paymentService.deletePayment(paymentId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Endpoint analityczny: zwraca dane zagregowane (suma kosztów w poszczególnych miesiącach)
    @GetMapping("/properties/{propertyId}/summary")
    public ResponseEntity<List<PaymentSummaryDto>> getMonthlySummary(@PathVariable Long propertyId) {
        List<PaymentSummaryDto> summary = paymentService.getMonthlySummary(propertyId);
        return ResponseEntity.ok(summary);
    }
}