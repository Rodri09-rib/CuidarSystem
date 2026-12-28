package com.rodri.dev.cuidar.dto;

import com.rodri.dev.cuidar.entity.NursingTechnician;

public record NursingTechnicianDto(
        Long id,
        String name,
        String email
) {
    public NursingTechnicianDto(NursingTechnician technician) {
        this(
                technician.getId(),
                technician.getName(),
                technician.getEmail()
        );
    }
}
