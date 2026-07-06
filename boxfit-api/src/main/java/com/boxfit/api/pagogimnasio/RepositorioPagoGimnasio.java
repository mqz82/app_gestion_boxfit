package com.boxfit.api.pagogimnasio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioPagoGimnasio extends JpaRepository<EntidadPagoGimnasio, UUID> {

    List<EntidadPagoGimnasio> findByGimnasioIdOrderByPeriodoFinDesc(UUID gimnasioId);

    Optional<EntidadPagoGimnasio> findFirstByGimnasioIdAndPeriodoFinGreaterThanEqualOrderByPeriodoFinDesc(UUID gimnasioId, LocalDate fecha);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM EntidadPagoGimnasio p WHERE p.estado = 'PAGADO'")
    java.math.BigDecimal sumarIngresosAcumulados();
}
