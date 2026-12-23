package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.PatientRequestDto;
import com.rodri.dev.cuidar.entity.Patient;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.PatientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Locale;


@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient createPatient(PatientRequestDto patientRequestDto) {

        Patient newPatient = new Patient();
        newPatient.setName(patientRequestDto.name());
        newPatient.setBirthDate(patientRequestDto.birthDate());
        newPatient.setGender(patientRequestDto.gender());
        newPatient.setCpf(patientRequestDto.cpf());
        newPatient.setPhone(patientRequestDto.phone());
        newPatient.setEmail(normalizeEmail(patientRequestDto.email()));
        newPatient.setAddress(patientRequestDto.address());
        newPatient.setBloodType(patientRequestDto.bloodType());
        newPatient.setMedicalHistory(patientRequestDto.medicalHistory());

        return patientRepository.save(newPatient);

    }

    public Page<Patient> findAll(Pageable pageable) {
        Pageable firstTen = PageRequest.of(
                pageable.getPageNumber(),
                10,
                pageable.getSort()
        );
        return patientRepository.findAll(firstTen);
    }

    public Patient findById(Long id ) {
        return patientRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Paciente não encontrado"));
    }

    public Patient updateById(Long id, PatientRequestDto patientRequestDto) {
        Patient updatePatient = patientRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Paciente não encontrado"));

        updatePatient.setName(patientRequestDto.name());
        updatePatient.setEmail(normalizeEmail(patientRequestDto.email()));
        updatePatient.setBirthDate(patientRequestDto.birthDate());
        updatePatient.setGender(patientRequestDto.gender());
        updatePatient.setCpf(patientRequestDto.cpf());
        updatePatient.setPhone(patientRequestDto.phone());
        updatePatient.setAddress(patientRequestDto.address());
        updatePatient.setBloodType(patientRequestDto.bloodType());
        updatePatient.setMedicalHistory(patientRequestDto.medicalHistory());

        return patientRepository.save(updatePatient);
    }

    public void deleteById(Long id) {
        patientRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Paciente não encontrado"));

        patientRepository.deleteById(id);
    }

    public String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

}
