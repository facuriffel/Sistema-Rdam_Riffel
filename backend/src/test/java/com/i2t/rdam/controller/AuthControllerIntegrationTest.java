package com.i2t.rdam.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.i2t.rdam.dto.auth.LoginRequest;
import com.i2t.rdam.dto.auth.RegistroCiudadanoRequest;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController — Tests de integración")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        // Crear usuario para tests de login
        if (!usuarioRepository.existsByEmail("test@rdam.gob.ar")) {
            Usuario admin = Usuario.builder()
                    .email("test@rdam.gob.ar")
                    .password(passwordEncoder.encode("TestPass123!"))
                    .nombre("Test")
                    .apellido("Usuario")
                    .rol(Usuario.Rol.ADMIN)
                    .activo(true)
                    .debeCambiarPassword(false)
                    .build();
            usuarioRepository.save(admin);
        }
    }

    // ======================== LOGIN ========================

    @Test
    @DisplayName("POST /auth/login con credenciales válidas → 200 + token JWT")
    void login_credencialesValidas_retorna200ConToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@rdam.gob.ar");
        request.setPassword("TestPass123!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    @DisplayName("POST /auth/login con contraseña incorrecta → 401 Unauthorized")
    void login_passwordIncorrecto_retorna401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@rdam.gob.ar");
        request.setPassword("PasswordIncorrecto!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("POST /auth/login con email inválido → 400 Validation Error")
    void login_emailInvalido_retorna400() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("no-es-un-email");
        request.setPassword("Password123!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    // ======================== REGISTRO ========================

    @Test
    @DisplayName("POST /auth/registro-ciudadano con datos válidos → 201 Created")
    void registrarCiudadano_datosValidos_retorna201() throws Exception {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setNombre("Nuevo");
        request.setApellido("Ciudadano");
        request.setEmail("nuevo@ciudadano.com");
        request.setCuil("20987654321");

        mockMvc.perform(post("/api/auth/registro-ciudadano")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /auth/registro-ciudadano con email duplicado → 422")
    void registrarCiudadano_emailDuplicado_retorna422() throws Exception {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setNombre("Test");
        request.setApellido("Dup");
        request.setEmail("test@rdam.gob.ar"); // ya existe
        request.setCuil("20111222333");

        mockMvc.perform(post("/api/auth/registro-ciudadano")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("EMAIL_DUPLICADO"));
    }

    @Test
    @DisplayName("POST /auth/registro-ciudadano con CUIL inválido → 400")
    void registrarCiudadano_cuilInvalido_retorna400() throws Exception {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setNombre("Test");
        request.setApellido("CUIL");
        request.setEmail("cuil-invalido@test.com");
        request.setCuil("123"); // CUIL inválido (no tiene 11 dígitos)

        mockMvc.perform(post("/api/auth/registro-ciudadano")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details.cuil").exists());
    }
}
