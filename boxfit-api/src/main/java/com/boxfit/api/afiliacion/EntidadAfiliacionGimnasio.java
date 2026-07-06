package com.boxfit.api.afiliacion;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.seguridad.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "afiliaciones_gimnasio")
public class EntidadAfiliacionGimnasio extends EntidadBase {

    @Column(name = "persona_id", nullable = false)
    private UUID personaId;

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public UUID getPersonaId() {
        return personaId;
    }

    public void setPersonaId(UUID personaId) {
        this.personaId = personaId;
    }

    public UUID getGimnasioId() {
        return gimnasioId;
    }

    public void setGimnasioId(UUID gimnasioId) {
        this.gimnasioId = gimnasioId;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
