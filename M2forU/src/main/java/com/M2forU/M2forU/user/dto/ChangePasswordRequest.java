package com.M2forU.M2forU.user.dto;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String currPassword;
    private String newPassword;
}
