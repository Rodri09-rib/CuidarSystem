package com.rodri.dev.cuidar.controller;

import com.rodri.dev.cuidar.dto.*;
import com.rodri.dev.cuidar.entity.Patient;
import com.rodri.dev.cuidar.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patient")

public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    public ResponseEntity<PatientDto> createPatient(@RequestBody @Valid PatientRequestDto patientRequestDto) {
        Patient newPatient = patientService.createPatient(patientRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PatientDto(newPatient));
    }

    @GetMapping
    public List<PatientDto> findAll(@PageableDefault(size = 10) Pageable pageable) {
        return patientService.findAll(pageable)
                .map(PatientDto::new)
                .getContent();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDto> findById(@PathVariable Long id) {
        Patient patient = patientService.findById(id);

        return ResponseEntity.ok().body(new PatientDto(patient));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientDto> updateById(@PathVariable Long id, @RequestBody @Valid PatientRequestDto patientRequestDto) {
        Patient updatePatient = patientService.updateById(id, patientRequestDto);

        return  ResponseEntity.ok().body(new PatientDto(updatePatient));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        patientService.findById(id);
        patientService.deleteById(id);
    }
}
