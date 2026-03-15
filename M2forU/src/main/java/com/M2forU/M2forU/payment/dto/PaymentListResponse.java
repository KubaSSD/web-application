package com.M2forU.M2forU.payment.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class PaymentListResponse extends APIResponseDto {
    private List<PaymentDto> payments;
    private BigDecimal totalUnpaid; // Suma zaległości
}