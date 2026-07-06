package com.boxfit.api.pago;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioPago extends JpaRepository<EntidadPago, UUID> {

    List<EntidadPago> findByGimnasioIdAndFechaBetweenOrderByFechaDesc(UUID gimnasioId, LocalDate desde, LocalDate hasta);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM EntidadPago p WHERE p.gimnasioId = :gimnasioId AND p.fecha >= :desde AND p.fecha <= :hasta")
    BigDecimal sumarMontoPorRango(@Param("gimnasioId") UUID gimnasioId, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("SELECT p.metodoPago, COALESCE(SUM(p.monto), 0), COUNT(p) FROM EntidadPago p WHERE p.gimnasioId = :gimnasioId AND p.fecha >= :desde AND p.fecha <= :hasta GROUP BY p.metodoPago")
    List<Object[]> sumarPorMetodo(@Param("gimnasioId") UUID gimnasioId, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    long countByGimnasioIdAndFechaBetween(UUID gimnasioId, LocalDate desde, LocalDate hasta);

    List<EntidadPago> findByGimnasioIdAndEstadoIn(UUID gimnasioId, List<String> estados);

    Optional<EntidadPago> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    List<EntidadPago> findByMembresiaIdOrderByFechaDesc(UUID membresiaId);

    List<EntidadPago> findByMiembroIdOrderByFechaDesc(UUID miembroId);
}
