package com.boxfit.api.entrenador;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioEntrenador extends JpaRepository<EntidadEntrenador, UUID> {

    List<EntidadEntrenador> findByGimnasioIdAndActivoTrue(UUID gimnasioId);

    Optional<EntidadEntrenador> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    Optional<EntidadEntrenador> findByUsuarioId(UUID usuarioId);
}
