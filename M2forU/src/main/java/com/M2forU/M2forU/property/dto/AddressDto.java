package com.M2forU.M2forU.property.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDto {
    @NotBlank(message = "Miasto jest wymagane")
    private String city;

    @NotBlank(message = "Ulica jest wymagana")
    private String street;

    @NotBlank(message = "Kod pocztowy jest wymagany")
    private String zipCode;

    @NotBlank(message = "Numer domu jest wymagany")
    private String houseNumber;
}