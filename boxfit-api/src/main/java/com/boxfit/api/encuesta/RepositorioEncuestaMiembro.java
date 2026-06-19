package com.boxfit.api.encuesta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioEncuestaMiembro extends JpaRepository<EntidadEncuestaMiembro, UUID> {

    List<EntidadEncuestaMiembro> findByMiembroIdAndRespondidaFalse(UUID miembroId);

    List<EntidadEncuestaMiembro> findByEncuestaId(UUID encuestaId);

    Optional<EntidadEncuestaMiembro> findByEncuestaIdAndMiembroId(UUID encuestaId, UUID miembroId);
}
