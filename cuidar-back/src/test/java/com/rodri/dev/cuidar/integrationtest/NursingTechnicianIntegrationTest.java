package com.rodri.dev.cuidar.integrationtest;

import com.rodri.dev.cuidar.dto.NursingTechnicianRequestDto;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.repository.NursingTechnicianRepository;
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
class NursingTechnicianIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NursingTechnicianRepository nursingTechnicianRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    private String token;

    @BeforeEach
    void setUp() {
        User user = new User("Rodri", "rodri@email.com", passwordEncoder.encode("1234"));
        user = userRepository.save(user);
        token = tokenService.createToken(user);
    }

    private NursingTechnicianRequestDto request(String name, String email, String password) {
        return new NursingTechnicianRequestDto(name, email, password);
    }

    @Test
    void shouldManageNursingTechnicianLifecycle() throws Exception {
        NursingTechnicianRequestDto createRequest = request(
                "Maria Silva", "Maria@Email.com", "1234");

        String createdResponse = mockMvc.perform(post("/nursing-technician")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Maria Silva"))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.birthDate").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = objectMapper.readTree(createdResponse).get("id").asLong();
        assertTrue(passwordEncoder.matches(
                "1234", nursingTechnicianRepository.findById(id).orElseThrow().getPassword()));

        mockMvc.perform(get("/nursing-technician")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].email").value("maria@email.com"));

        mockMvc.perform(get("/nursing-technician/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria Silva"));

        NursingTechnicianRequestDto updateRequest = request(
                "Maria Atualizada", "MARIA.NOVA@EMAIL.COM", "5678");
        mockMvc.perform(put("/nursing-technician/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria Atualizada"))
                .andExpect(jsonPath("$.email").value("maria.nova@email.com"));
        assertTrue(passwordEncoder.matches(
                "5678", nursingTechnicianRepository.findById(id).orElseThrow().getPassword()));

        mockMvc.perform(delete("/nursing-technician/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertEquals(0, nursingTechnicianRepository.count());
    }

    @Test
    void shouldRejectCreateWithInvalidFields() throws Exception {
        NursingTechnicianRequestDto request = new NursingTechnicianRequestDto(
                " ", "email-invalido", " ");

        mockMvc.perform(post("/nursing-technician")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(0, nursingTechnicianRepository.count());
    }
}
