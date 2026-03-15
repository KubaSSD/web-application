package com.M2forU.M2forU.user.controller;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.dto.LoginRequest;
import com.M2forU.M2forU.user.dto.LoginResponse;
import com.M2forU.M2forU.user.dto.RegisterRequest;
import com.M2forU.M2forU.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<APIResponseDto> register(@RequestBody @Valid RegisterRequest request) {
        APIResponseDto apiResponse = authService.register(request);
        return new ResponseEntity<>(apiResponse, apiResponse.getStatus());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return new ResponseEntity<>(response, response.getStatus());
    }
}