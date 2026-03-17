package com.i2t.rdam.repository;

import com.i2t.rdam.model.DocumentoAdjunto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoAdjuntoRepository extends JpaRepository<DocumentoAdjunto, Long> {

    List<DocumentoAdjunto> findBySolicitudId(Long solicitudId);

    void deleteBySolicitudId(Long solicitudId);
}
