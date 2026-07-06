package com.boxfit.api.miembro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositorioMiembro extends JpaRepository<EntidadMiembro, UUID> {

    List<EntidadMiembro> findByGimnasioIdAndActivoTrue(UUID gimnasioId);

    @Query("SELECT COUNT(m) FROM EntidadMiembro m WHERE m.gimnasioId = :gimnasioId AND m.activo = true")
    long countByGimnasioIdAndActivoTrue(UUID gimnasioId);

    Optional<EntidadMiembro> findByIdAndGimnasioId(UUID id, UUID gimnasioId);

    @Query(value = """
            SELECT m.* FROM miembros m
            JOIN personas p ON p.id = m.persona_id
            WHERE m.gimnasio_id = :gimnasioId
              AND m.activo = true
              AND (
                LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR LOWER(p.apellido_paterno) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR LOWER(p.apellido_materno) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR LOWER(p.correo) LIKE LOWER(CONCAT('%', :busqueda, '%'))
              )
            """, nativeQuery = true)
    List<EntidadMiembro> buscarPorNombreCorreo(UUID gimnasioId, String busqueda);

    Optional<EntidadMiembro> findByUsuarioIdAndGimnasioId(UUID usuarioId, UUID gimnasioId);
}
