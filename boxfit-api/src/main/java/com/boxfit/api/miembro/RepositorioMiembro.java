package com.boxfit.api.miembro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioMiembro extends JpaRepository<EntidadMiembro, UUID> {

    List<EntidadMiembro> findByGimnasioIdAndActivoTrue(UUID gimnasioId);

    Optional<EntidadMiembro> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    List<EntidadMiembro> findByGimnasioIdAndNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            UUID gimnasioId, String nombre, String apellido);
}
