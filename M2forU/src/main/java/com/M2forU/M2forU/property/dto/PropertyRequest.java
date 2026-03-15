package com.M2forU.M2forU.property.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyRequest {

    @NotBlank(message = "Tytuł jest wymagany")
    private String title;

    private String description;

    @NotNull(message = "Cena jest wymagana")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cena musi być większa od 0")
    private BigDecimal price;

    @NotNull(message = "Powierzchnia jest wymagana")
    private Double area;

    @NotNull(message = "Liczba pokoi jest wymagana")
    private Integer roomCount;

    @NotNull(message = "Adres jest wymagany")
    @Valid
    private AddressDto address;

    private String tenantEmail;

    private Boolean isPromoted;

    private Boolean isActive;
}