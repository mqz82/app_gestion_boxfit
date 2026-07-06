package com.boxfit.api.persona;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioPersona extends JpaRepository<EntidadPersona, UUID> {

    Optional<EntidadPersona> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
