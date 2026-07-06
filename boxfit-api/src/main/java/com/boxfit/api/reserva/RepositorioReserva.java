package com.boxfit.api.reserva;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioReserva extends JpaRepository<EntidadReserva, UUID> {

    Optional<EntidadReserva> findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(UUID gimnasioId, UUID miembroId, UUID claseId, List<EstadoReserva> estados);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM EntidadReserva r WHERE r.claseId = :claseId AND r.estado IN :estados")
    List<EntidadReserva> findByClaseIdAndEstadoInWithLock(@Param("claseId") UUID claseId, @Param("estados") List<EstadoReserva> estados);

    List<EntidadReserva> findByClaseIdAndEstadoIn(UUID claseId, List<EstadoReserva> estados);

    List<EntidadReserva> findAllByClaseIdAndEstado(UUID claseId, EstadoReserva estado);

    List<EntidadReserva> findByGimnasioIdAndMiembroIdAndClaseIdIn(UUID gimnasioId, UUID miembroId, List<UUID> claseIds);

    long countByMiembroIdAndEstadoInAndClaseIdIn(UUID miembroId, List<EstadoReserva> estados, List<UUID> claseIds);

    List<EntidadReserva> findByGimnasioIdAndMiembroIdAndEstadoIn(UUID gimnasioId, UUID miembroId, List<EstadoReserva> estados);
}
