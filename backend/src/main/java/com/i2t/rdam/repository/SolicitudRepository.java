package com.i2t.rdam.repository;

import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    Optional<Solicitud> findByNumeroSolicitud(String numeroSolicitud);

    Optional<Solicitud> findByIdTransaccion(String idTransaccion);

    Page<Solicitud> findByCiudadano(Usuario ciudadano, Pageable pageable);

    Page<Solicitud> findByRevisor(Usuario revisor, Pageable pageable);

    /**
     * Query dinámica para el dashboard interno.
     * Aplica filtros opcionales por estado, CUIL del ciudadano, número de solicitud
     * y rango de fechas.
     */
    @Query("""
            SELECT s FROM Solicitud s
            JOIN s.ciudadano c
            WHERE (:estado IS NULL OR s.estado = :estado)
              AND (:cuil IS NULL OR c.cuil = :cuil)
              AND (:numero IS NULL OR s.numeroSolicitud LIKE %:numero%)
              AND (:desde IS NULL OR s.createdAt >= :desde)
              AND (:hasta IS NULL OR s.createdAt <= :hasta)
            """)
    Page<Solicitud> findDashboard(
            @Param("estado") Solicitud.Estado estado,
            @Param("cuil") String cuil,
            @Param("numero") String numero,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);

    /** Para el cron que cancela solicitudes expiradas */
    @Query("""
            SELECT s FROM Solicitud s
            WHERE s.estado = 'PENDIENTE'
              AND s.fechaLimitePago < :ahora
            """)
    List<Solicitud> findExpiradas(@Param("ahora") LocalDateTime ahora);

    /** Genera el próximo número secuencial del año para armar RDAM-YYYY-NNNNN */
    @Query("SELECT COUNT(s) FROM Solicitud s WHERE YEAR(s.createdAt) = :anio")
    long countByAnio(@Param("anio") int anio);
}
