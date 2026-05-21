package com.backend.store.controller;

import com.backend.store.DTO.UserRequestDTO;
import com.backend.store.DTO.UserResponseDTO;
import com.backend.store.DTO.ApiResponse;
import com.backend.store.entity.User;
import com.backend.store.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(
            @RequestBody UserRequestDTO request) {

        User user = userService.registerUser(request);

        UserResponseDTO response = UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .roles(user.getRoles())
                .build();

        return ResponseEntity.ok(
                ApiResponse.<UserResponseDTO>builder()
                        .status("success")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}