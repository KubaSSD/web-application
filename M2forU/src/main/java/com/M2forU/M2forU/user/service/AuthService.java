package com.M2forU.M2forU.user.service;

import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.dto.LoginRequest;
import com.M2forU.M2forU.user.dto.LoginResponse;
import com.M2forU.M2forU.user.dto.RegisterRequest;
import com.M2forU.M2forU.user.dto.UserDataDto;
import com.M2forU.M2forU.user.repository.UserRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final com.M2forU.M2forU.config.JwtService jwtService;

    public APIResponseDto register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Użytkownik o takim emailu już istnieje");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());


        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        return APIResponseDto.builder()
                .message("Użytkownik zarejestrowany pomyślnie")
                .status(HttpStatus.OK)
                // errorCode domyślnie będzie 0, więc nie musisz go podawać, jeśli nie chcesz
                .build();

    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles("USER")
                .build();

        String token = jwtService.generateToken(userDetails);

        UserDataDto userData = UserDataDto.builder()
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();


        return LoginResponse.builder()
                .message("Zalogowano pomyślnie")
                .status(HttpStatus.OK)
                .token(token)
                .user(userData)
                .build();
    }
}