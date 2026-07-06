package com.boxfit.api.membresia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioMembresia extends JpaRepository<EntidadMembresia, UUID> {

    Optional<EntidadMembresia> findFirstByMiembroIdAndEstadoOrderByFechaInicioDesc(UUID miembroId, String estado);

    List<EntidadMembresia> findByMiembroIdOrderByFechaInicioDesc(UUID miembroId);

    List<EntidadMembresia> findByGimnasioIdAndEstado(UUID gimnasioId, String estado);

    List<EntidadMembresia> findByGimnasioIdAndFechaFinBetween(UUID gimnasioId, java.time.LocalDate desde, java.time.LocalDate hasta);

    Optional<EntidadMembresia> findByIdAndGimnasioId(UUID id, UUID gimnasioId);
}
