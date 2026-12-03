package com.rodri.dev.cuidar.dto;

import com.rodri.dev.cuidar.entity.Patient;
import com.rodri.dev.cuidar.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientDto(
        Long id,
        String name,
        LocalDate birthDate,
        Gender gender,
        String cpf,
        String phone,
        String email,
        String address,
        String bloodType,
        String medicalHistory,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public PatientDto(Patient patient) {
        this(
                patient.getId(),
                patient.getName(),
                patient.getBirthDate(),
                patient.getGender(),
                patient.getCpf(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getBloodType(),
                patient.getMedicalHistory(),
                patient.isActive(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}
