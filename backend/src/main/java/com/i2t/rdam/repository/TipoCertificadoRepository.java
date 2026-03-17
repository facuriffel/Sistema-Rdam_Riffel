package com.i2t.rdam.repository;

import com.i2t.rdam.model.TipoCertificado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoCertificadoRepository extends JpaRepository<TipoCertificado, Long> {

    List<TipoCertificado> findAllByActivoTrue();

    Optional<TipoCertificado> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
