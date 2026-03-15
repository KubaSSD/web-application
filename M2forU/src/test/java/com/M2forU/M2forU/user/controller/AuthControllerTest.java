package com.M2forU.M2forU.user.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.dto.LoginRequest;
import com.M2forU.M2forU.user.dto.LoginResponse;
import com.M2forU.M2forU.user.dto.RegisterRequest;
import com.M2forU.M2forU.user.service.AuthService;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_RegisterUser_When_DataIsCorrect() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("Haslo123!");
        request.setFirstName("Test");
        request.setLastName("User");

        APIResponseDto response = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Użytkownik zarejestrowany pomyślnie")
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Użytkownik zarejestrowany pomyślnie"));
    }

    @Test
    void should_LoginUser_And_ReturnToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("Haslo123!");

        // POPRAWKA: Dodano .status(HttpStatus.OK), aby uniknąć błędu HttpStatusCode must not be null
        LoginResponse loginResponse = LoginResponse.builder()
                .status(HttpStatus.OK)
                .token("fake-jwt-token")
                .message("Zalogowano pomyślnie")
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.message").value("Zalogowano pomyślnie"));
    }
}