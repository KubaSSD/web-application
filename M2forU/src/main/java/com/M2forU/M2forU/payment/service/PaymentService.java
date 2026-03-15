package com.M2forU.M2forU.payment.service;

import com.M2forU.M2forU.payment.dto.CreatePaymentRequest;
import com.M2forU.M2forU.payment.dto.PaymentDto;
import com.M2forU.M2forU.payment.dto.PaymentListResponse;
import com.M2forU.M2forU.payment.model.Payment;
import com.M2forU.M2forU.payment.repository.PaymentRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.payment.dto.PaymentSummaryDto;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PropertyRepository propertyRepository;

    @Transactional
    public APIResponseDto createPayment(Long propertyId, CreatePaymentRequest request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setDate(request.getDate());
        payment.setType(request.getType());
        // Możliwość dodania płatności od razu jako opłaconej (np. historycznej)
        payment.setPaid(request.isPaid());
        payment.setProperty(property);

        paymentRepository.save(payment);

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Payment created successfully")
                .build();
    }

    // Pobiera listę płatności ORAZ oblicza sumę zaległości (totalUnpaid)
    public PaymentListResponse getPayments(Long propertyId) {
        List<Payment> payments = paymentRepository.findByPropertyIdOrderByDateDesc(propertyId);

        List<PaymentDto> paymentDtos = payments.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        // Logika biznesowa: sumowanie kwot z nieopłaconych rachunków
        BigDecimal totalUnpaid = payments.stream()
                .filter(p -> !p.isPaid())
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return PaymentListResponse.builder()
                .status(HttpStatus.OK)
                .payments(paymentDtos)
                .totalUnpaid(totalUnpaid)
                .build();
    }

    // Szybka zmiana statusu na opłacony (np. przycisk "Zapłać" w UI)
    @Transactional
    public APIResponseDto markAsPaid(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaid(true);
        paymentRepository.save(payment);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Payment marked as paid")
                .build();
    }

    @Transactional
    public APIResponseDto updatePayment(Long paymentId, CreatePaymentRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setAmount(request.getAmount());
        payment.setDate(request.getDate());
        payment.setType(request.getType());
        payment.setPaid(request.isPaid());

        paymentRepository.save(payment);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Payment updated successfully")
                .build();
    }

    @Transactional
    public APIResponseDto deletePayment(Long paymentId) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new RuntimeException("Payment not found");
        }
        paymentRepository.deleteById(paymentId);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Payment deleted successfully")
                .build();
    }

    // Pobiera dane do wykresu/statystyk (sumy wydatków per miesiąc)
    public List<PaymentSummaryDto> getMonthlySummary(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new RuntimeException("Property not found");
        }
        return paymentRepository.getMonthlySummaryByPropertyId(propertyId);
    }

    private PaymentDto mapToDto(Payment payment) {
        return PaymentDto.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .date(payment.getDate())
                .type(payment.getType())
                .isPaid(payment.isPaid())
                .build();
    }

}