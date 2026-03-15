package com.M2forU.M2forU.user.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.user.dto.UserDataDto; // Zmieniono z UserDto
import com.M2forU.M2forU.user.dto.UserResponse;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.M2forU.M2forU.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void should_ReturnCurrentUser_When_TokenIsValid() throws Exception {
        String email = "token_user@example.com";

        // Przygotowujemy dane, które zwróci serwis (UserDataDto zamiast UserDto)
        UserDataDto userDataDto = UserDataDto.builder()
                .email(email)
                .firstName("Token")
                .lastName("User")
                // Usunięto .id() i .role(), ponieważ UserDataDto ich nie posiada
                .build();

        UserResponse userResponse = UserResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano dane użytkownika")
                .user(userDataDto)
                .build();

        // Symulujemy zachowanie serwisu
        when(userService.getCurrentUser(any())).thenReturn(userResponse);

        // Symulujemy zalogowanego użytkownika
        TestingAuthenticationToken principal = new TestingAuthenticationToken(email, null);

        mockMvc.perform(get("/api/users/me")
                        .principal(principal)) // Wstrzykujemy użytkownika
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.firstName").value("Token"));
    }
}