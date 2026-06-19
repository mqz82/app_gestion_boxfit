package com.boxfit.api.encuesta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioEncuesta extends JpaRepository<EntidadEncuesta, UUID> {

    List<EntidadEncuesta> findByGimnasioId(UUID gimnasioId);

    Optional<EntidadEncuesta> findByIdAndGimnasioId(UUID id, UUID gimnasioId);
}
