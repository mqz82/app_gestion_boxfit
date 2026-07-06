package com.boxfit.api.asistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioAsistencia extends JpaRepository<EntidadAsistencia, UUID> {

    List<EntidadAsistencia> findByGimnasioIdAndMiembroIdAndFechaCheckinBetween(UUID gimnasioId, UUID miembroId, LocalDateTime desde, LocalDateTime hasta);

    List<EntidadAsistencia> findByGimnasioIdAndClaseIdAndFechaCheckinBetween(UUID gimnasioId, UUID claseId, LocalDateTime desde, LocalDateTime hasta);

    List<EntidadAsistencia> findByGimnasioIdAndFechaCheckinBetween(UUID gimnasioId, LocalDateTime desde, LocalDateTime hasta);

}
