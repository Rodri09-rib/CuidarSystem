package com.rodri.dev.cuidar.integrationtest;

import com.rodri.dev.cuidar.dto.PatientRequestDto;
import com.rodri.dev.cuidar.entity.Patient;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.enums.Gender;
import com.rodri.dev.cuidar.repository.PatientRepository;
import com.rodri.dev.cuidar.repository.UserRepository;
import com.rodri.dev.cuidar.service.TokenService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class PatientIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    private Patient savedPatient;
    private String token;

    @BeforeEach
    void setUp() {
        User user = new User("Rodri", "rodri@email.com", passwordEncoder.encode("1234"));
        user = userRepository.save(user);
        token = tokenService.createToken(user);

        savedPatient = patientRepository.save(new Patient(
                "Maria Silva",
                LocalDate.of(1995, 5, 10),
                Gender.FEMININO,
                "123.456.789-00",
                "(11) 99999-0000",
                "maria@email.com",
                "Rua das Flores, 10",
                "O+",
                "Nenhum histórico relevante"
        ));
    }

    private PatientRequestDto patientRequest(String name, String email, String cpf) {
        return new PatientRequestDto(
                name,
                email,
                LocalDate.of(1998, 8, 20),
                Gender.MASCULINO,
                cpf,
                "(11) 98888-7777",
                "Rua Nova, 25",
                "A+",
                "Hipertensão controlada"
        );
    }

    @Test
    void shouldCreatePatient() throws Exception {
        PatientRequestDto request = patientRequest("João Souza", "Joao@Email.com", "987.654.321-00");
        long countBefore = patientRepository.count();

        mockMvc.perform(post("/patient")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("João Souza"))
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.active").value(true));

        assertEquals(countBefore + 1, patientRepository.count());
        assertTrue(patientRepository.findAll().stream()
                .anyMatch(patient -> "joao@email.com".equals(patient.getEmail())));
    }

    @Test
    void shouldRejectCreatePatientWithBlankOrNullFields() throws Exception {
        PatientRequestDto request = new PatientRequestDto(
                " ", "", null, null, " ", " ", " ", " ", " ");
        long countBefore = patientRepository.count();

        mockMvc.perform(post("/patient")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(countBefore, patientRepository.count());
    }

    @Test
    void shouldRequireAuthenticationForPatientEndpoints() throws Exception {
        mockMvc.perform(get("/patient")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientRequest("Ana", "ana@email.com", "111.111.111-11"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidJwtForPatientEndpoints() throws Exception {
        mockMvc.perform(get("/patient")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldListPatients() throws Exception {
        mockMvc.perform(get("/patient")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(savedPatient.getId()))
                .andExpect(jsonPath("$[0].name").value("Maria Silva"))
                .andExpect(jsonPath("$[0].email").value("maria@email.com"));
    }

    @Test
    void shouldFindPatientById() throws Exception {
        mockMvc.perform(get("/patient/{id}", savedPatient.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedPatient.getId()))
                .andExpect(jsonPath("$.name").value("Maria Silva"))
                .andExpect(jsonPath("$.birthDate").value("1995-05-10"))
                .andExpect(jsonPath("$.gender").value("FEMININO"))
                .andExpect(jsonPath("$.cpf").value("123.456.789-00"));
    }

    @Test
    void shouldReturnNotFoundForUnknownPatient() throws Exception {
        PatientRequestDto request = patientRequest("Ana", "ana@email.com", "111.111.111-11");

        mockMvc.perform(get("/patient/{id}", 999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/patient/{id}", 999L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/patient/{id}", 999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdatePatient() throws Exception {
        PatientRequestDto request = patientRequest("Maria Atualizada", "Maria.Nova@Email.com", "222.222.222-22");

        mockMvc.perform(put("/patient/{id}", savedPatient.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedPatient.getId()))
                .andExpect(jsonPath("$.name").value("Maria Atualizada"))
                .andExpect(jsonPath("$.email").value("maria.nova@email.com"))
                .andExpect(jsonPath("$.cpf").value("222.222.222-22"))
                .andExpect(jsonPath("$.bloodType").value("A+"));

        Patient updatedPatient = patientRepository.findById(savedPatient.getId()).orElseThrow();
        assertEquals("Maria Atualizada", updatedPatient.getName());
        assertEquals("maria.nova@email.com", updatedPatient.getEmail());
    }

    @Test
    void shouldRejectUpdatePatientWithInvalidFields() throws Exception {
        PatientRequestDto request = new PatientRequestDto(
                " ", "email-invalido", null, null, " ", " ", " ", " ", " ");

        mockMvc.perform(put("/patient/{id}", savedPatient.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        Patient patient = patientRepository.findById(savedPatient.getId()).orElseThrow();
        assertEquals("Maria Silva", patient.getName());
    }

    @Test
    void shouldDeletePatient() throws Exception {
        mockMvc.perform(delete("/patient/{id}", savedPatient.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertTrue(patientRepository.findById(savedPatient.getId()).isEmpty());
    }
}
