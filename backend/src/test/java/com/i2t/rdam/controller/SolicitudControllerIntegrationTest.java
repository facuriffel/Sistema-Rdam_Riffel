package com.i2t.rdam.controller;

import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.UsuarioRepository;
import com.i2t.rdam.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("SolicitudController — Tests de integración (seguridad)")
class SolicitudControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    private String ciudadanoToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        // Ciudadano
        Usuario ciudadano = usuarioRepository.findByEmail("ciudadano@test.com").orElseGet(() -> {
            Usuario u = Usuario.builder()
                    .email("ciudadano@test.com").password(passwordEncoder.encode("Pass123!"))
                    .nombre("Ciudadano").apellido("Test").cuil("20111222333")
                    .rol(Usuario.Rol.CIUDADANO).activo(true).debeCambiarPassword(false).build();
            return usuarioRepository.save(u);
        });
        UserDetails udCiudadano = userDetailsService.loadUserByUsername(ciudadano.getEmail());
        ciudadanoToken = "Bearer " + jwtService.generateToken(udCiudadano);

        // Admin
        Usuario admin = usuarioRepository.findByEmail("admin@test.com").orElseGet(() -> {
            Usuario u = Usuario.builder()
                    .email("admin@test.com").password(passwordEncoder.encode("Admin123!"))
                    .nombre("Admin").apellido("Test")
                    .rol(Usuario.Rol.ADMIN).activo(true).debeCambiarPassword(false).build();
            return usuarioRepository.save(u);
        });
        UserDetails udAdmin = userDetailsService.loadUserByUsername(admin.getEmail());
        adminToken = "Bearer " + jwtService.generateToken(udAdmin);
    }

    @Test
    @DisplayName("GET /solicitudes/dashboard sin autenticación → 403 Forbidden")
    void dashboard_sinAuth_retorna403() throws Exception {
        mockMvc.perform(get("/api/solicitudes/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /solicitudes/dashboard como CIUDADANO → 403 Forbidden")
    void dashboard_comoCiudadano_retorna403() throws Exception {
        mockMvc.perform(get("/api/solicitudes/dashboard")
                .header("Authorization", ciudadanoToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /solicitudes/dashboard como ADMIN → 200 OK (lista vacía)")
    void dashboard_comoAdmin_retorna200() throws Exception {
        mockMvc.perform(get("/api/solicitudes/dashboard")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("GET /solicitudes/mis-solicitudes como CIUDADANO → 200 OK")
    void misSolicitudes_comoCiudadano_retorna200() throws Exception {
        mockMvc.perform(get("/api/solicitudes/mis-solicitudes")
                .header("Authorization", ciudadanoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("GET /solicitudes/mis-solicitudes sin auth → 403 Forbidden")
    void misSolicitudes_sinAuth_retorna403() throws Exception {
        mockMvc.perform(get("/api/solicitudes/mis-solicitudes"))
                .andExpect(status().isForbidden());
    }
}
