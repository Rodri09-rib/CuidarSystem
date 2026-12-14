package com.rodri.dev.cuidar.integrationtest;

import com.rodri.dev.cuidar.dto.LoginRequestDto;
import com.rodri.dev.cuidar.dto.UserRequestDto;
import com.rodri.dev.cuidar.entity.User;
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
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    private User savedUser;
    private String token;

    @BeforeEach
    void setUp() {
        User user = new User("Rodri", "rodri@email.com", passwordEncoder.encode("1234"));
        savedUser = userRepository.save(user);
        token = tokenService.createToken(savedUser);
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserRequestDto userRequestDto = new UserRequestDto("Ana", "  Ana@Email.com  ", "1234");
        long countBefore = userRepository.count();

        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@email.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        User createdUser = userRepository.findByEmail("ana@email.com").orElseThrow();
        assertEquals(countBefore + 1, userRepository.count());
        assertTrue(passwordEncoder.matches("1234", createdUser.getPassword()));
    }

    @Test
    void shouldRejectCreateUserWithBlankFields() throws Exception {
        UserRequestDto userRequestDto = new UserRequestDto(" ", "", " ");
        long countBefore = userRepository.count();

        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequestDto)))
                .andExpect(status().isBadRequest());

        assertEquals(countBefore, userRepository.count());
    }

    @Test
    void shouldLoginWithNormalizedEmail() throws Exception {
        LoginRequestDto loginRequestDto = new LoginRequestDto("  RODRI@Email.com  ", "1234");

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()))
                .andExpect(jsonPath("$.email").value("rodri@email.com"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldUseLoginJwtToAccessProtectedEndpoint() throws Exception {
        LoginRequestDto loginRequestDto = new LoginRequestDto("rodri@email.com", "1234");

        String response = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDto)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String loginToken = objectMapper.readTree(response).get("token").asText();

        mockMvc.perform(get("/user/{id}", savedUser.getId())
                        .header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()));
    }

    @Test
    void shouldRejectLoginWithIncorrectPassword() throws Exception {
        LoginRequestDto loginRequestDto = new LoginRequestDto("rodri@email.com", "wrong");

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidJwtForProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/user")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRequireAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/user"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldListUsers() throws Exception {
        mockMvc.perform(get("/user")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(savedUser.getId()))
                .andExpect(jsonPath("$[0].email").value("rodri@email.com"));
    }

    @Test
    void shouldFindUserById() throws Exception {
        mockMvc.perform(get("/user/{id}", savedUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()))
                .andExpect(jsonPath("$.name").value("Rodri"))
                .andExpect(jsonPath("$.email").value("rodri@email.com"));
    }

    @Test
    void shouldReturnNotFoundForUnknownUser() throws Exception {
        UserRequestDto updateRequest = new UserRequestDto("Ana", "ana@email.com", "1234");

        mockMvc.perform(get("/user/{id}", 999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/user/{id}", 999L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/user/{id}", 999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateUser() throws Exception {
        UserRequestDto updateRequest = new UserRequestDto("Rodri Atualizado", "  Novo@Email.com  ", "nova123");

        mockMvc.perform(put("/user/{id}", savedUser.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()))
                .andExpect(jsonPath("$.name").value("Rodri Atualizado"))
                .andExpect(jsonPath("$.email").value("novo@email.com"));

        User updatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("nova123", updatedUser.getPassword()));
    }

    @Test
    void shouldDeleteUser() throws Exception {
        mockMvc.perform(delete("/user/{id}", savedUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertTrue(userRepository.findById(savedUser.getId()).isEmpty());
    }
}
