package com.boxfit.api.logro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioLogro extends JpaRepository<EntidadLogro, UUID> {

    @Query("SELECT l FROM EntidadLogro l WHERE l.gimnasioId IS NULL OR l.gimnasioId = :gimnasioId")
    List<EntidadLogro> findGlobalesYDelGimnasio(@Param("gimnasioId") UUID gimnasioId);

    List<EntidadLogro> findByTipo(String tipo);
}
