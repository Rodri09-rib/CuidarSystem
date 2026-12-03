package com.rodri.dev.cuidar.dto;

import com.rodri.dev.cuidar.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PatientRequestDto(

        @NotBlank(message = "Nome é obrigatório")
        String name,
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        String email,
        @NotNull(message = "Data de nascimento é obrigatória")
        LocalDate birthDate,
        @NotNull(message = "Gênero é obrigatório")
        Gender gender,
        @NotBlank(message = "CPF é obrigatório")
        String cpf,
        @NotBlank(message = "Telefone é obrigatório")
        String phone,
        @NotBlank(message = "Endereço é obrigatório")
        String address,
        @NotBlank(message = "Tipo sanguíneo é obrigatório")
        String bloodType,
        @NotBlank(message = "Histórico médico é obrigatório")
        String medicalHistory

) {
   @Override
   public String toString() {
       return "PatientRequestDto[name=" + name
               + ", email=" + email
               + ", birthDate=" + birthDate
               + ", gender=" + gender
               + ", cpf=" + cpf
               + ", phone=" + phone
               + ", address=" + address
               + ", bloodType=" + bloodType
               + ", medicalHistory=" + medicalHistory
               + "]";
   }
}
