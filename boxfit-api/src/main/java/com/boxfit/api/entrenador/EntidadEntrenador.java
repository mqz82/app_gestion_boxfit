package com.boxfit.api.entrenador;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "entrenadores")
public class EntidadEntrenador extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "persona_id", nullable = false)
    private UUID personaId;

    @Column(name = "afiliacion_id", nullable = false)
    private UUID afiliacionId;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public UUID getPersonaId() { return personaId; }
    public void setPersonaId(UUID personaId) { this.personaId = personaId; }
    public UUID getAfiliacionId() { return afiliacionId; }
    public void setAfiliacionId(UUID afiliacionId) { this.afiliacionId = afiliacionId; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
