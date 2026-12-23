package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.PatientRequestDto;
import com.rodri.dev.cuidar.entity.Patient;
import com.rodri.dev.cuidar.enums.Gender;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @InjectMocks
    private PatientService patientService;

    @Mock
    private PatientRepository patientRepository;

    @Test
    void createPatient() {
        PatientRequestDto patientRequestDto = new PatientRequestDto(
                "Rodri",
                " rodri@email.com",
                LocalDate.of(1999, 1, 1),
                Gender.MASCULINO,
                "123.344.556-78",
                "(81)91293-1233",
                "Rua 2, Asa norte, Goiás, Brasilia, Brasil",
                "A-",
                "Alergico a poeira");

        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Patient createdPatient = patientService.createPatient(patientRequestDto);

        assertAll(
                () -> assertNotNull(createdPatient),
                () -> assertEquals("rodri@email.com", createdPatient.getEmail()),
                () -> assertEquals("Rodri", createdPatient.getName())
        );

        verify(patientRepository).save(createdPatient);
    }

    @Test
    void findAllUsesPaginationWithTenPatients() {

        Patient patient1 = new Patient(
                "Rodri",
                LocalDate.of(1999, 1, 1),
                Gender.MASCULINO,
                "12334455678",
                "(81)91293-1233",
                "rodri@email.com",
                "Rua 2, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        Patient patient2 = new Patient(
                "Ana",
                LocalDate.of(1998, 2, 1),
                Gender.FEMININO,
                "12334455456",
                "(81)91293-1343",
                "ana@email.com",
                "Rua 3, Asa sul, Brasília",
                "A+",
                "Alergica a poeira"
        );

        Pageable requestedPage = PageRequest.of(1, 25);
        when(patientRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(patient1, patient2)));

        Page<Patient> patients = patientService.findAll(requestedPage);

        assertAll(
                () -> assertEquals("Rodri", patients.getContent().get(0).getName()),
                () -> assertEquals("Ana", patients.getContent().get(1).getName())
        );

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(patientRepository).findAll(pageableCaptor.capture());
        assertEquals(1, pageableCaptor.getValue().getPageNumber());
        assertEquals(10, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void findById() {
        Patient patient = new Patient(
                "Rodri",
                LocalDate.of(1999, 1, 1),
                Gender.MASCULINO,
                "12334455678",
                "(81)91293-1233",
                "rodri@email.com",
                "Rua 2, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        Patient patientFound = patientService.findById(1L);

        assertNotNull(patientFound);
        assertEquals("Rodri", patientFound.getName());

        verify(patientRepository).findById(1L);
    }

    @Test
    void patientNotFoundById() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> patientService.findById(99L));

        assertNotNull(exception.getMessage());
        verify(patientRepository).findById(99L);
    }

    @Test
    void updateById() {
        Patient patient = new Patient(
                "Rodri",
                LocalDate.of(1999, 1, 1),
                Gender.MASCULINO,
                "12334455678",
                "(81)91293-1233",
                "rodri@email.com",
                "Rua 2, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        PatientRequestDto updatePatient = new PatientRequestDto(
                "Rodrigo",
                "rodrigo@email.com",
                LocalDate.of(1998, 1, 1),
                Gender.MASCULINO,
                "12334455608",
                "(81)91293-1243",
                "Rua 9, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Patient updatedPatient = patientService.updateById(1L, updatePatient);

        assertAll(
                () -> assertNotNull(updatedPatient),
                () -> assertEquals("Rodrigo", updatedPatient.getName())
        );

        verify(patientRepository).findById(1L);
        verify(patientRepository).save(updatedPatient);

    }

    @Test
    void updateByIdNotFound() {
        PatientRequestDto updatePatient = new PatientRequestDto(
                "Rodrigo",
                "rodrigo@email.com",
                LocalDate.of(1998, 1, 1),
                Gender.MASCULINO,
                "12334455608",
                "(81)91293-1243",
                "Rua 9, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> patientService.updateById(99L, updatePatient));

        assertNotNull(exception.getMessage());
        verify(patientRepository).findById(99L);
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void deleteById() {
        Patient patient = new Patient(
                "Rodri",
                LocalDate.of(1999, 1, 1),
                Gender.MASCULINO,
                "12334455678",
                "(81)91293-1233",
                "rodri@email.com",
                "Rua 2, Asa norte, Brasília",
                "A-",
                "Alergico a poeira"
        );

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        assertDoesNotThrow(() -> patientService.deleteById(1L));

        verify(patientRepository).findById(1L);
        verify(patientRepository).deleteById(1L);
    }

    @Test
    void deleteByIdNotFound() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> patientService.deleteById(99L));

        assertEquals("Paciente não encontrado", exception.getMessage());
        verify(patientRepository).findById(99L);
        verify(patientRepository, never()).deleteById(anyLong());
    }
}
