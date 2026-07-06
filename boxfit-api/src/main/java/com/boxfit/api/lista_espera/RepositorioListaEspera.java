package com.boxfit.api.lista_espera;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioListaEspera extends JpaRepository<EntidadListaEspera, UUID> {

    int countByClaseIdAndEstado(UUID claseId, String estado);

    Optional<EntidadListaEspera> findByClaseIdAndMiembroIdAndEstado(UUID claseId, UUID miembroId, String estado);
    
    List<EntidadListaEspera> findByClaseIdAndEstadoOrderByFechaInscripcionAsc(UUID claseId, String estado);
}
