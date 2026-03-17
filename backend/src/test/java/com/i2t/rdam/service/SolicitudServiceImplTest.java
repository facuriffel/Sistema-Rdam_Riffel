package com.i2t.rdam.service;

import com.i2t.rdam.dto.solicitud.CrearSolicitudRequest;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.model.TipoCertificado;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.DocumentoAdjuntoRepository;
import com.i2t.rdam.repository.HistorialEstadoRepository;
import com.i2t.rdam.repository.SolicitudRepository;
import com.i2t.rdam.repository.TipoCertificadoRepository;
import com.i2t.rdam.service.impl.PluspagosService;
import com.i2t.rdam.service.impl.SolicitudServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SolicitudServiceImpl — Tests unitarios")
class SolicitudServiceImplTest {

    @Mock
    private SolicitudRepository solicitudRepository;
    @Mock
    private TipoCertificadoRepository tipoCertRepository;
    @Mock
    private DocumentoAdjuntoRepository documentoRepository;
    @Mock
    private HistorialEstadoRepository historialRepository;
    @Mock
    private AuthService authService;
    @Mock
    private StorageService storageService;
    @Mock
    private PluspagosService pluspagosService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private SolicitudServiceImpl solicitudService;

    private Usuario ciudadano;
    private Usuario revisor;
    private TipoCertificado tipoCert;
    private Solicitud solicitudEnRevision;

    @BeforeEach
    void setUp() {
        ciudadano = Usuario.builder()
                .id(1L).email("ciudadano@test.com").nombre("Juan").apellido("Pérez")
                .cuil("20123456789").rol(Usuario.Rol.CIUDADANO).activo(true).build();

        revisor = Usuario.builder()
                .id(2L).email("revisor@test.com").nombre("Ana").apellido("García")
                .rol(Usuario.Rol.REVISOR).activo(true).build();

        tipoCert = TipoCertificado.builder()
                .id(1L).nombre("Antecedentes Penales").montoArancel(BigDecimal.valueOf(500))
                .activo(true).documentosRequeridos(new ArrayList<>()).build();

        solicitudEnRevision = Solicitud.builder()
                .id(10L).numeroSolicitud("RDAM-2026-00001")
                .ciudadano(ciudadano).tipoCertificado(tipoCert)
                .estado(Solicitud.Estado.PAGADA).revisor(revisor)
                .documentos(new ArrayList<>()).historial(new ArrayList<>())
                .build();
    }

    // ======================== CREAR ========================

    @Test
    @DisplayName("crear() con tipo de certificado inactivo — lanza BusinessException TIPO_INACTIVO")
    void crear_tipoCertificadoInactivo_lanzaBusinessException() {
        tipoCert.setActivo(false);
        CrearSolicitudRequest request = new CrearSolicitudRequest();
        request.setTipoCertificadoId(1L);

        when(authService.getUsuarioActual()).thenReturn(ciudadano);
        when(tipoCertRepository.findById(1L)).thenReturn(Optional.of(tipoCert));

        assertThatThrownBy(() -> solicitudService.crear(request))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("TIPO_INACTIVO");
    }

    @Test
    @DisplayName("crear() exitoso — genera número de solicitud y registra historial")
    void crear_exitoso_generaNumeroYRegistraHistorial() {
        CrearSolicitudRequest request = new CrearSolicitudRequest();
        request.setTipoCertificadoId(1L);

        when(authService.getUsuarioActual()).thenReturn(ciudadano);
        when(tipoCertRepository.findById(1L)).thenReturn(Optional.of(tipoCert));
        when(solicitudRepository.countByAnio(anyInt())).thenReturn(0L);
        when(solicitudRepository.save(any(Solicitud.class))).thenAnswer(i -> {
            Solicitud s = i.getArgument(0);
            s.setId(99L);
            return s;
        });

        var response = solicitudService.crear(request);

        assertThat(response.getNumeroSolicitud()).matches("RDAM-\\d{4}-\\d{5}");
        assertThat(response.getEstado()).isEqualTo("PENDIENTE");
        assertThat(response.getFechaLimitePago()).isNotNull();
        verify(historialRepository).save(any());
        verify(emailService).enviarCambioEstado(any(), any(), any(), any(), any(), any(), isNull());
    }

    // ======================== INICIAR PAGO ========================

    @Test
    @DisplayName("iniciarPago() con estado incorrecto — lanza BusinessException ESTADO_INVALIDO")
    void iniciarPago_estadoInvalido_lanzaBusinessException() {
        Solicitud solicitudPublicada = Solicitud.builder()
                .id(10L).ciudadano(ciudadano).estado(Solicitud.Estado.PUBLICADA)
                .tipoCertificado(tipoCert).documentos(new ArrayList<>()).historial(new ArrayList<>()).build();

        when(authService.getUsuarioActual()).thenReturn(ciudadano);
        when(solicitudRepository.findById(10L)).thenReturn(Optional.of(solicitudPublicada));

        assertThatThrownBy(() -> solicitudService.iniciarPago(10L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("ESTADO_INVALIDO");
    }

    // ======================== RECHAZAR ========================

    @Test
    @DisplayName("rechazar() con motivo muy corto — lanza BusinessException MOTIVO_INVALIDO")
    void rechazar_motivoMuyCorto_lanzaBusinessException() {
        // Nota: la validación del motivo ocurre ANTES de buscar la solicitud en BD,
        // por lo que NO se requiere stub del repositorio (Mockito strict mode rechaza
        // stubs innecesarios)
        assertThatThrownBy(() -> solicitudService.rechazar(10L, "corto"))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("MOTIVO_INVALIDO");
    }

    // ======================== EMITIR ========================

    @Test
    @DisplayName("emitir() cuando solicitud está PAGADA — cambia a PUBLICADA y registra URL PDF")
    void emitir_cuandoPagada_cambiaEstadoAEmitida() {
        Solicitud solicitudPagada = Solicitud.builder()
                .id(10L).numeroSolicitud("RDAM-2026-00001")
                .ciudadano(ciudadano).tipoCertificado(tipoCert)
                .estado(Solicitud.Estado.PAGADA).revisor(revisor)
                .documentos(new ArrayList<>()).historial(new ArrayList<>())
                .build();

        when(authService.getUsuarioActual()).thenReturn(revisor);
        when(solicitudRepository.findById(10L)).thenReturn(Optional.of(solicitudPagada));
        when(solicitudRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var response = solicitudService.emitir(10L);

        assertThat(response.getEstado()).isEqualTo("PUBLICADA");
        assertThat(response.getUrlDescargaCertificado()).contains("RDAM-2026-00001");
        verify(emailService).enviarCambioEstado(any(), any(), any(), any(), any(), any(), contains("listo"));
    }
}
