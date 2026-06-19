package com.boxfit.api.usuario;

import com.boxfit.api.seguridad.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioUsuario extends JpaRepository<EntidadUsuario, UUID> {

    Optional<EntidadUsuario> findByCorreo(String correo);

    List<EntidadUsuario> findByGimnasioIdAndRol(UUID gimnasioId, Rol rol);

    boolean existsByCorreo(String correo);
}
