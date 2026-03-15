package com.M2forU.M2forU.user.controller;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.dto.ChangePasswordRequest;
import com.M2forU.M2forU.user.dto.UpdateUserRequest;
import com.M2forU.M2forU.user.dto.UserResponse;
import com.M2forU.M2forU.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @PatchMapping("/change-password")
    public ResponseEntity<APIResponseDto> changePassword(
            @RequestBody ChangePasswordRequest request,
            Principal connectedUser)
    {
        APIResponseDto apiResponseDto = userService.changePassword(request, connectedUser);
        return new ResponseEntity<>(apiResponseDto, apiResponseDto.getStatus());
    }


    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Principal connectedUser) {
        UserResponse userResponse = userService.getCurrentUser(connectedUser);
        return new ResponseEntity<>(userResponse, userResponse.getStatus());
    }


    @DeleteMapping("/delete-account")
    public ResponseEntity<APIResponseDto> deleteAccount(Principal connectedUser) {
        APIResponseDto response = userService.deleteAccount(connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }


    @PutMapping("/me")
    public ResponseEntity<APIResponseDto> updateProfile(
            @RequestBody UpdateUserRequest request,
            Principal connectedUser
    )
    {
        APIResponseDto apiResponseDto = userService.updateProfile(request, connectedUser);
        return new ResponseEntity<>(apiResponseDto, apiResponseDto.getStatus());
    }
}