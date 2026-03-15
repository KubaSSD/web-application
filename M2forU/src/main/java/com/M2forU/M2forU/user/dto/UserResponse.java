package com.M2forU.M2forU.user.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class UserResponse extends APIResponseDto {
    private UserDataDto user;
}