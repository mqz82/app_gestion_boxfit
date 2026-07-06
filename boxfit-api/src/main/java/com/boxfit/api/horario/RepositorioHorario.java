package com.boxfit.api.horario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioHorario extends JpaRepository<EntidadHorario, UUID> {

    List<EntidadHorario> findByGimnasioId(UUID gimnasioId);

    Optional<EntidadHorario> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    List<EntidadHorario> findAllByIdInAndGimnasioId(Collection<UUID> ids, UUID gimnasioId);
}
