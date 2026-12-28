package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.NursingTechnicianRequestDto;
import com.rodri.dev.cuidar.entity.NursingTechnician;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.NursingTechnicianRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class NursingTechnicianService {

    private final NursingTechnicianRepository nursingTechnicianRepository;
    private final PasswordEncoder passwordEncoder;

    public NursingTechnicianService(
            NursingTechnicianRepository nursingTechnicianRepository,
            PasswordEncoder passwordEncoder) {
        this.nursingTechnicianRepository = nursingTechnicianRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public NursingTechnician createNursingTechnician(NursingTechnicianRequestDto request) {
        NursingTechnician technician = new NursingTechnician();
        applyRequest(technician, request);
        return nursingTechnicianRepository.save(technician);
    }

    public Page<NursingTechnician> findAll(Pageable pageable) {
        Pageable firstTen = PageRequest.of(
                pageable.getPageNumber(),
                10,
                pageable.getSort()
        );
        return nursingTechnicianRepository.findAll(firstTen);
    }

    public NursingTechnician findById(Long id) {
        return nursingTechnicianRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Técnico de enfermagem não encontrado"));
    }

    public NursingTechnician updateById(Long id, NursingTechnicianRequestDto request) {
        NursingTechnician technician = nursingTechnicianRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Técnico de enfermagem não encontrado"));
        applyRequest(technician, request);
        return nursingTechnicianRepository.save(technician);
    }

    public void deleteById(Long id) {
        findById(id);
        nursingTechnicianRepository.deleteById(id);
    }

    private void applyRequest(NursingTechnician technician, NursingTechnicianRequestDto request) {
        technician.setName(request.name());
        technician.setEmail(normalizeEmail(request.email()));
        technician.setPassword(passwordEncoder.encode(request.password()));
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
