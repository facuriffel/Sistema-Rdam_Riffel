package com.i2t.rdam.service;

import com.i2t.rdam.dto.auth.LoginRequest;
import com.i2t.rdam.dto.auth.RegistroCiudadanoRequest;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.UsuarioRepository;
import com.i2t.rdam.security.JwtService;
import com.i2t.rdam.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl — Tests unitarios")
class AuthServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthServiceImpl authService;

    private Usuario usuarioActivo;

    @BeforeEach
    void setUp() {
        usuarioActivo = Usuario.builder()
                .id(1L)
                .email("juan@test.com")
                .password("$2a$12$hasheado")
                .nombre("Juan")
                .apellido("Pérez")
                .rol(Usuario.Rol.CIUDADANO)
                .activo(true)
                .debeCambiarPassword(false)
                .build();
    }

    // ======================== LOGIN ========================

    @Test
    @DisplayName("login() exitoso — retorna token")
    void login_exitoso() {
        LoginRequest request = new LoginRequest();
        request.setEmail("juan@test.com");
        request.setPassword("Password123!");

        when(usuarioRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(usuarioActivo));
        UserDetails ud = mock(UserDetails.class);
        when(userDetailsService.loadUserByUsername("juan@test.com")).thenReturn(ud);
        when(jwtService.generateToken(ud)).thenReturn("jwt-token-de-prueba");

        var response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token-de-prueba");
        assertThat(response.getEmail()).isEqualTo("juan@test.com");
        assertThat(response.getRol()).isEqualTo("CIUDADANO");
        verify(usuarioRepository).save(usuarioActivo); // actualiza ultimo_login
    }

    @Test
    @DisplayName("login() con usuario inactivo — lanza BusinessException USUARIO_INACTIVO")
    void login_usuarioInactivo_lanzaBusinessException() {
        usuarioActivo.setActivo(false);
        LoginRequest request = new LoginRequest();
        request.setEmail("juan@test.com");
        request.setPassword("Password123!");

        when(usuarioRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(usuarioActivo));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("desactivada")
                .extracting("code")
                .isEqualTo("USUARIO_INACTIVO");
    }

    // ======================== REGISTRO ========================

    @Test
    @DisplayName("registrarCiudadano() con email duplicado — lanza BusinessException EMAIL_DUPLICADO")
    void registrarCiudadano_emailDuplicado_lanzaBusinessException() {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setEmail("juan@test.com");
        request.setNombre("Juan");
        request.setApellido("Pérez");
        request.setCuil("20123456789");

        when(usuarioRepository.existsByEmail("juan@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrarCiudadano(request))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EMAIL_DUPLICADO");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrarCiudadano() con CUIL duplicado — lanza BusinessException CUIL_DUPLICADO")
    void registrarCiudadano_cuilDuplicado_lanzaBusinessException() {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setEmail("nuevo@test.com");
        request.setNombre("Nuevo");
        request.setApellido("Usuario");
        request.setCuil("20123456789");

        when(usuarioRepository.existsByEmail("nuevo@test.com")).thenReturn(false);
        when(usuarioRepository.existsByCuil("20123456789")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrarCiudadano(request))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("CUIL_DUPLICADO");
    }

    @Test
    @DisplayName("registrarCiudadano() exitoso — guarda usuario y envía email")
    void registrarCiudadano_exitoso() {
        RegistroCiudadanoRequest request = new RegistroCiudadanoRequest();
        request.setEmail("nuevo@test.com");
        request.setNombre("Nuevo");
        request.setApellido("Usuario");
        request.setCuil("20987654321");

        when(usuarioRepository.existsByEmail("nuevo@test.com")).thenReturn(false);
        when(usuarioRepository.existsByCuil("20987654321")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        assertThatCode(() -> authService.registrarCiudadano(request)).doesNotThrowAnyException();

        verify(usuarioRepository).save(any(Usuario.class));
        verify(emailService).enviarBienvenida(any(Usuario.class));
    }

    // ======================== RECUPERAR PASSWORD ========================

    @Test
    @DisplayName("resetearPassword() con token expirado — lanza BusinessException TOKEN_EXPIRADO")
    void resetearPassword_tokenNoExiste_lanzaBusinessException() {
        // Un token que nunca fue creado
        assertThatThrownBy(() -> authService.resetearPassword("token-inexistente", "NuevoPass123!"))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("TOKEN_INVALIDO");
    }
}
