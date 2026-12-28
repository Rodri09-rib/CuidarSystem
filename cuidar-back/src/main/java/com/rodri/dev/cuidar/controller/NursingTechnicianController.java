package com.rodri.dev.cuidar.controller;

import com.rodri.dev.cuidar.dto.NursingTechnicianDto;
import com.rodri.dev.cuidar.dto.NursingTechnicianRequestDto;
import com.rodri.dev.cuidar.entity.NursingTechnician;
import com.rodri.dev.cuidar.service.NursingTechnicianService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/nursing-technician")
public class NursingTechnicianController {

    private final NursingTechnicianService nursingTechnicianService;

    public NursingTechnicianController(NursingTechnicianService nursingTechnicianService) {
        this.nursingTechnicianService = nursingTechnicianService;
    }

    @PostMapping
    public ResponseEntity<NursingTechnicianDto> createNursingTechnician(
            @RequestBody @Valid NursingTechnicianRequestDto request) {
        NursingTechnician technician = nursingTechnicianService.createNursingTechnician(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new NursingTechnicianDto(technician));
    }

    @GetMapping
    public List<NursingTechnicianDto> findAll(@PageableDefault(size = 10) Pageable pageable) {
        return nursingTechnicianService.findAll(pageable)
                .map(NursingTechnicianDto::new)
                .getContent();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NursingTechnicianDto> findById(@PathVariable Long id) {
        NursingTechnician technician = nursingTechnicianService.findById(id);
        return ResponseEntity.ok(new NursingTechnicianDto(technician));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NursingTechnicianDto> updateById(
            @PathVariable Long id,
            @RequestBody @Valid NursingTechnicianRequestDto request) {
        NursingTechnician technician = nursingTechnicianService.updateById(id, request);
        return ResponseEntity.ok(new NursingTechnicianDto(technician));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        nursingTechnicianService.deleteById(id);
    }
}
