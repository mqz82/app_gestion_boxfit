package com.boxfit.api.afiliacion;

import com.boxfit.api.seguridad.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioAfiliacionGimnasio extends JpaRepository<EntidadAfiliacionGimnasio, UUID> {

    Optional<EntidadAfiliacionGimnasio> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    List<EntidadAfiliacionGimnasio> findByPersonaIdAndActivoTrue(UUID personaId);

    Optional<EntidadAfiliacionGimnasio> findByPersonaIdAndGimnasioId(UUID personaId, UUID gimnasioId);

    List<EntidadAfiliacionGimnasio> findByGimnasioIdAndRolIn(UUID gimnasioId, List<Rol> roles);

    boolean existsByPersonaIdAndGimnasioId(UUID personaId, UUID gimnasioId);
}
