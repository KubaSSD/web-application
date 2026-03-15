package com.M2forU.M2forU.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PaymentSummaryDto {
    private int year;
    private int month;
    private BigDecimal totalAmount;
}