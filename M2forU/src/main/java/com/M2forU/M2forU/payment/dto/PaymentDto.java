package com.M2forU.M2forU.payment.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class PaymentDto {
    private Long id;
    private BigDecimal amount;
    private LocalDate date;
    private String type;
    private boolean isPaid;
}