package com.boxfit.api.gimnasio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioGimnasio extends JpaRepository<EntidadGimnasio, UUID> {

    List<EntidadGimnasio> findByActivoTrue();
}
