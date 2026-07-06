package com.boxfit.api.logro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioLogroMiembro extends JpaRepository<EntidadLogroMiembro, UUID> {

    List<EntidadLogroMiembro> findByMiembroId(UUID miembroId);

    long countByMiembroId(UUID miembroId);

    boolean existsByMiembroIdAndLogroId(UUID miembroId, UUID logroId);
}
