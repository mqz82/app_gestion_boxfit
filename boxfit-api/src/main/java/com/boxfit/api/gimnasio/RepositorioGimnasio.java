package com.boxfit.api.gimnasio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public interface RepositorioGimnasio extends JpaRepository<EntidadGimnasio, UUID> {

    List<EntidadGimnasio> findByActivoTrue();

    long countByFechaTrialExpiracionIsNotNull();

    @Query("""
        SELECT COUNT(g)
        FROM EntidadGimnasio g
        WHERE g.fechaTrialExpiracion IS NOT NULL
          AND EXISTS (SELECT 1 FROM com.boxfit.api.pagogimnasio.EntidadPagoGimnasio p WHERE p.gimnasioId = g.id)
        """)
    long countConPagosYTrial();

    @Query(value = """
        SELECT DATE_TRUNC('month', g.creado_en) AS mes, COUNT(*) AS total
        FROM gimnasios g
        GROUP BY DATE_TRUNC('month', g.creado_en)
        ORDER BY mes
        """, nativeQuery = true)
    List<Map<String, Object>> contarCreadosPorMes();
}
