package com.rodri.dev.cuidar.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRequestDto(

        @NotBlank(message = "Nome é obrigatório")
        String name,

        @NotBlank(message = "Email é obrigatório")
        String email,

        @NotBlank(message = "Senha é obrigatório")
        String password
) {
        @Override
        public String toString() {
                return "UserRequestDto[email = " + email + " password = xxx]";
        }
}
