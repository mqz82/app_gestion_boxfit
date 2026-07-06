package com.boxfit.api.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioUsuario extends JpaRepository<EntidadUsuario, UUID> {

    Optional<EntidadUsuario> findByPersonaId(UUID personaId);
}
