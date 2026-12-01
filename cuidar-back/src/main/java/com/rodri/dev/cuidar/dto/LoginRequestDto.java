package com.rodri.dev.cuidar.dto;

import jakarta.validation.constraints.NotNull;

public record LoginRequestDto(

        @NotNull(message = "Name is required")
        String email,
        @NotNull(message = "Password is required")
        String password
) {
}
