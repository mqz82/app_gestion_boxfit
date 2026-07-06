package com.boxfit.api.clase;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioClase extends JpaRepository<EntidadClase, UUID> {
    Optional<EntidadClase> findByHorarioIdAndFecha(UUID horarioId, LocalDate fecha);
    List<EntidadClase> findByGimnasioIdAndFechaBetween(UUID gimnasioId, LocalDate desde, LocalDate hasta);
    List<EntidadClase> findAllByEstado(String estado);
}
