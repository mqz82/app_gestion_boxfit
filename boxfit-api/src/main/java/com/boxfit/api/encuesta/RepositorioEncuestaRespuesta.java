package com.boxfit.api.encuesta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioEncuestaRespuesta extends JpaRepository<EntidadEncuestaRespuesta, UUID> {

    List<EntidadEncuestaRespuesta> findByEncuestaId(UUID encuestaId);

    boolean existsByEncuestaIdAndMiembroId(UUID encuestaId, UUID miembroId);
}
