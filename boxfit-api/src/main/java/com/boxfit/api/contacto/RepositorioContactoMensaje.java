package com.boxfit.api.contacto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioContactoMensaje extends JpaRepository<EntidadContactoMensaje, UUID> {

    List<EntidadContactoMensaje> findByGimnasioIdOrderByCreadoEnDesc(UUID gimnasioId);

    long countByGimnasioIdAndLeidoFalse(UUID gimnasioId);
}
