package com.M2forU.M2forU.user.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class LoginResponse extends APIResponseDto {

    private String token;
    private UserDataDto user;
}