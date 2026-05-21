package com.backend.store.DTO;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiResponse<T> {

    private String status;        // success / error
    private T data;               // actual response
    private LocalDateTime timestamp;
}