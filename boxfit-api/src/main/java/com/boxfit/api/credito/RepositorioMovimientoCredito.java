package com.boxfit.api.credito;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioMovimientoCredito extends JpaRepository<EntidadMovimientoCredito, UUID> {

    List<EntidadMovimientoCredito> findByMembresiaIdOrderByFechaDesc(UUID membresiaId);

    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM EntidadMovimientoCredito m WHERE m.miembroId = :miembroId")
    Integer sumarCreditosPorMiembro(@Param("miembroId") UUID miembroId);
}
