package com.boxfit.api.asistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioAsistencia extends JpaRepository<EntidadAsistencia, UUID> {

    List<EntidadAsistencia> findByGimnasioIdAndFecha(UUID gimnasioId, LocalDate fecha);

    Optional<EntidadAsistencia> findByGimnasioIdAndMiembroIdAndFecha(UUID gimnasioId, UUID miembroId, LocalDate fecha);

    @Query("SELECT COUNT(a) FROM EntidadAsistencia a WHERE a.gimnasioId = :gimnasioId AND a.miembroId = :miembroId AND a.fecha >= :desde")
    int contarAsistenciasDesde(@Param("gimnasioId") UUID gimnasioId, @Param("miembroId") UUID miembroId, @Param("desde") LocalDate desde);

    @Query("SELECT a.miembroId, COUNT(a) FROM EntidadAsistencia a WHERE a.gimnasioId = :gimnasioId AND a.fecha >= :desde GROUP BY a.miembroId")
    List<Object[]> contarAsistenciasPorMiembroDesde(@Param("gimnasioId") UUID gimnasioId, @Param("desde") LocalDate desde);
}
