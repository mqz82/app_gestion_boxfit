package com.boxfit.api.rutina;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioRutina extends JpaRepository<EntidadRutina, UUID> {

    List<EntidadRutina> findByGimnasioId(UUID gimnasioId);

    Optional<EntidadRutina> findByIdAndGimnasioId(UUID id, UUID gimnasioId);
}
