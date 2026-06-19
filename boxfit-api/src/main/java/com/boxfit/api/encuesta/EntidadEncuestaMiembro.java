package com.boxfit.api.encuesta;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "encuestas_miembros")
public class EntidadEncuestaMiembro extends EntidadBase {

    @Column(name = "encuesta_id", nullable = false)
    private UUID encuestaId;

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @Column(name = "enviada_en", nullable = false)
    private LocalDateTime enviadaEn;

    @Column(name = "respondida", nullable = false)
    private boolean respondida = false;

    public UUID getEncuestaId() { return encuestaId; }
    public void setEncuestaId(UUID encuestaId) { this.encuestaId = encuestaId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public LocalDateTime getEnviadaEn() { return enviadaEn; }
    public void setEnviadaEn(LocalDateTime enviadaEn) { this.enviadaEn = enviadaEn; }
    public boolean isRespondida() { return respondida; }
    public void setRespondida(boolean respondida) { this.respondida = respondida; }
}
