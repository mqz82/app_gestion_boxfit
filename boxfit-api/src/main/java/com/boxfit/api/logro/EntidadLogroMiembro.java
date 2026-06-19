package com.boxfit.api.logro;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "logros_miembros")
public class EntidadLogroMiembro extends EntidadBase {

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @Column(name = "logro_id", nullable = false)
    private UUID logroId;

    @Column(name = "obtenido_en", nullable = false)
    private LocalDateTime obtenidoEn;

    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getLogroId() { return logroId; }
    public void setLogroId(UUID logroId) { this.logroId = logroId; }
    public LocalDateTime getObtenidoEn() { return obtenidoEn; }
    public void setObtenidoEn(LocalDateTime obtenidoEn) { this.obtenidoEn = obtenidoEn; }
}
