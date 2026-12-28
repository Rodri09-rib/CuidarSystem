package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.NursingTechnicianRequestDto;
import com.rodri.dev.cuidar.entity.NursingTechnician;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.NursingTechnicianRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NursingTechnicianServiceTest {

    @InjectMocks
    private NursingTechnicianService nursingTechnicianService;

    @Mock
    private NursingTechnicianRepository nursingTechnicianRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldCreateNursingTechnician() {
        NursingTechnicianRequestDto request = new NursingTechnicianRequestDto(
                "Maria Silva", "  Maria@Email.com  ", "1234");

        when(passwordEncoder.encode("1234")).thenReturn("encoded-password");
        when(nursingTechnicianRepository.save(any(NursingTechnician.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NursingTechnician created = nursingTechnicianService.createNursingTechnician(request);

        assertAll(
                () -> assertNotNull(created),
                () -> assertEquals("Maria Silva", created.getName()),
                () -> assertEquals("maria@email.com", created.getEmail()),
                () -> assertEquals("encoded-password", created.getPassword())
        );
        verify(passwordEncoder).encode("1234");
        verify(nursingTechnicianRepository).save(created);
    }

    @Test
    void shouldFindAllWithTenItemsPerPage() {
        NursingTechnician technician = new NursingTechnician("Maria", "maria@email.com", "encoded");
        Pageable requested = PageRequest.of(2, 25);
        when(nursingTechnicianRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(technician)));

        List<NursingTechnician> result = nursingTechnicianService.findAll(requested).getContent();

        assertEquals(1, result.size());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(nursingTechnicianRepository).findAll(captor.capture());
        assertEquals(2, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
    }

    @Test
    void shouldFindById() {
        NursingTechnician technician = new NursingTechnician("Maria", "maria@email.com", "encoded");
        when(nursingTechnicianRepository.findById(1L)).thenReturn(Optional.of(technician));

        assertEquals(technician, nursingTechnicianService.findById(1L));
        verify(nursingTechnicianRepository).findById(1L);
    }

    @Test
    void shouldThrowWhenNotFound() {
        when(nursingTechnicianRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> nursingTechnicianService.findById(99L));

        assertEquals("Técnico de enfermagem não encontrado", exception.getMessage());
        verify(nursingTechnicianRepository).findById(99L);
    }

    @Test
    void shouldUpdateById() {
        NursingTechnician technician = new NursingTechnician("Maria", "maria@email.com", "old-encoded");
        NursingTechnicianRequestDto request = new NursingTechnicianRequestDto(
                "Maria Atualizada", " MARIA.NOVA@EMAIL.COM ", "5678");

        when(nursingTechnicianRepository.findById(1L)).thenReturn(Optional.of(technician));
        when(passwordEncoder.encode("5678")).thenReturn("new-encoded");
        when(nursingTechnicianRepository.save(any(NursingTechnician.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NursingTechnician updated = nursingTechnicianService.updateById(1L, request);

        assertAll(
                () -> assertEquals("Maria Atualizada", updated.getName()),
                () -> assertEquals("maria.nova@email.com", updated.getEmail()),
                () -> assertEquals("new-encoded", updated.getPassword())
        );
        verify(nursingTechnicianRepository).findById(1L);
        verify(passwordEncoder).encode("5678");
        verify(nursingTechnicianRepository).save(technician);
    }

    @Test
    void shouldThrowWhenUpdatingMissingTechnician() {
        NursingTechnicianRequestDto request = new NursingTechnicianRequestDto("Maria", "maria@email.com", "1234");
        when(nursingTechnicianRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> nursingTechnicianService.updateById(99L, request));

        verify(passwordEncoder, never()).encode(anyString());
        verify(nursingTechnicianRepository, never()).save(any(NursingTechnician.class));
    }

    @Test
    void shouldDeleteById() {
        NursingTechnician technician = new NursingTechnician("Maria", "maria@email.com", "encoded");
        when(nursingTechnicianRepository.findById(1L)).thenReturn(Optional.of(technician));

        assertDoesNotThrow(() -> nursingTechnicianService.deleteById(1L));

        verify(nursingTechnicianRepository).findById(1L);
        verify(nursingTechnicianRepository).deleteById(1L);
    }

    @Test
    void shouldNotDeleteMissingTechnician() {
        when(nursingTechnicianRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> nursingTechnicianService.deleteById(99L));

        verify(nursingTechnicianRepository).findById(99L);
        verify(nursingTechnicianRepository, never()).deleteById(anyLong());
    }
}
