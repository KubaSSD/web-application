package com.M2forU.M2forU.user.service;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.dto.ChangePasswordRequest;
import com.M2forU.M2forU.user.dto.UserResponse;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private Principal principal;

    @InjectMocks
    private UserService userService;

    @Test
    void should_ChangePassword_When_OldPasswordIsCorrect() {
        String email = "test@example.com";
        String oldPass = "oldPass";
        String newPass = "newPass";
        String encodedOld = "encodedOld";
        String encodedNew = "encodedNew";

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrPassword(oldPass);
        request.setNewPassword(newPass);

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedOld);

        when(principal.getName()).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(oldPass, encodedOld)).thenReturn(true);
        when(passwordEncoder.encode(newPass)).thenReturn(encodedNew);

        APIResponseDto response = userService.changePassword(request, principal);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals("Hasło zostało zmienione pomyślnie", response.getMessage());

        verify(userRepository).save(argThat(u -> u.getPassword().equals(encodedNew)));
    }

    @Test
    void should_ThrowException_When_OldPasswordIsIncorrect() {
        String email = "test@example.com";
        String oldPass = "wrongPass";

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrPassword(oldPass);
        request.setNewPassword("newPass");

        User user = new User();
        user.setEmail(email);
        user.setPassword("encodedRealPass");

        when(principal.getName()).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(oldPass, "encodedRealPass")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> userService.changePassword(request, principal));
        verify(userRepository, never()).save(any());
    }

    @Test
    void should_ReturnCurrentUser_When_UserExists() {
        String email = "jan@example.com";
        User user = new User();
        user.setEmail(email);
        user.setFirstName("Jan");
        user.setLastName("Kowalski");

        when(principal.getName()).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        UserResponse response = userService.getCurrentUser(principal);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertNotNull(response.getUser());
        assertEquals("Jan", response.getUser().getFirstName());
        assertEquals("Kowalski", response.getUser().getLastName());
        assertEquals(email, response.getUser().getEmail());
    }

    @Test
    void should_DeleteAccount_When_UserExists() {
        String email = "usuwany@example.com";
        User user = new User();
        user.setEmail(email);

        when(principal.getName()).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        APIResponseDto response = userService.deleteAccount(principal);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals("Konto zostało usunięte pomyślnie", response.getMessage());

        verify(userRepository).delete(user);
    }
}