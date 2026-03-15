package com.M2forU.M2forU.user.service;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.dto.ChangePasswordRequest;
import com.M2forU.M2forU.user.dto.UpdateUserRequest;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.dto.UserDataDto;
import com.M2forU.M2forU.user.dto.UserResponse;
import com.M2forU.M2forU.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public APIResponseDto changePassword(ChangePasswordRequest request, Principal connectedUser){
        var email = connectedUser.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono użytkownika o emailu: " + email));

        if(!passwordEncoder.matches(request.getCurrPassword(), user.getPassword())){
            throw new IllegalStateException("Podano Nieprawidłowe Hasło");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return APIResponseDto.builder()
                .message("Hasło zostało zmienione pomyślnie")
                .status(HttpStatus.OK)
                .build();
    }
    public UserResponse getCurrentUser(Principal connectedUser) {
        String email = connectedUser.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        UserDataDto userData = UserDataDto.builder()
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();

        return UserResponse.builder()
                .message("Pobrano dane użytkownika")
                .status(org.springframework.http.HttpStatus.OK)
                .user(userData)
                .build();
    }
    public APIResponseDto deleteAccount(Principal connectedUser) {
        String email = connectedUser.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        userRepository.delete(user);

        return APIResponseDto.builder()
                .message("Konto zostało usunięte pomyślnie")
                .status(HttpStatus.OK)
                .build();
    }
    public APIResponseDto updateProfile(UpdateUserRequest request, Principal connectedUser) {
        User user = userRepository.findByEmail(connectedUser.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());

        userRepository.save(user);

        return APIResponseDto.builder()
                .message("Profil został zaktualizowany")
                .status(HttpStatus.OK)
                .build();

    }
}
