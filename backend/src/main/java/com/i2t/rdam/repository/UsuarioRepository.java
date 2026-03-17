package com.i2t.rdam.repository;

import com.i2t.rdam.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByCuil(String cuil);

    boolean existsByEmail(String email);

    boolean existsByCuil(String cuil);

    List<Usuario> findAllByRol(Usuario.Rol rol);

    List<Usuario> findAllByActivoTrue();
}
