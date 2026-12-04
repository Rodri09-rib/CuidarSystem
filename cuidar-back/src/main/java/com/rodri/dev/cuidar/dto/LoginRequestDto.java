package com.rodri.dev.cuidar.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(

        @NotBlank(message = "Email é obrigatório")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        String password
) {
    @Override
    public String toString() {
        return "LoginRequestDto[email = " + email + " password = xxx]";
    }
}
