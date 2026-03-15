package com.M2forU.M2forU.user.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
