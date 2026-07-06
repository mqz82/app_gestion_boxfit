package com.boxfit.api.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioPlan extends JpaRepository<EntidadPlan, UUID> {
    List<EntidadPlan> findByGimnasioId(UUID gimnasioId);
    Optional<EntidadPlan> findByIdAndGimnasioId(UUID id, UUID gimnasioId);
}
