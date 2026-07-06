package com.boxfit.api.miembro;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

// NOTA: Los datos personales (nombre, apellido, correo, telefono, fecha_nacimiento)
// ahora viven en la entidad Persona. Esta tabla solo conserva referencias y datos de negocio.

@Entity
@Table(name = "miembros")
public class EntidadMiembro extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "persona_id", nullable = false)
    private UUID personaId;

    @Column(name = "afiliacion_id", nullable = false)
    private UUID afiliacionId;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "score_riesgo")
    private Integer scoreRiesgo;

    @Column(name = "ultima_asistencia")
    private LocalDate ultimaAsistencia;

    @Column(name = "dias_asistidos_30d")
    private int diasAsistidos30d;

    @Column(name = "racha_actual")
    private int rachaActual = 0;

    @Column(name = "nivel")
    private int nivel = 1;

    @Column(name = "plan_id")
    private UUID planId;

    @Column(name = "fecha_activacion_membresia")
    private LocalDate fechaActivacionMembresia;

    @Column(name = "fecha_expiracion_membresia")
    private LocalDate fechaExpiracionMembresia;

    @Column(name = "clases_consumidas_este_mes")
    private int clasesConsumidasEsteMes = 0;

    @Column(name = "bloqueo_hasta")
    private LocalDateTime bloqueoHasta;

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
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public Integer getScoreRiesgo() { return scoreRiesgo; }
    public void setScoreRiesgo(Integer scoreRiesgo) { this.scoreRiesgo = scoreRiesgo; }
    public LocalDate getUltimaAsistencia() { return ultimaAsistencia; }
    public void setUltimaAsistencia(LocalDate ultimaAsistencia) { this.ultimaAsistencia = ultimaAsistencia; }
    public int getDiasAsistidos30d() { return diasAsistidos30d; }
    public void setDiasAsistidos30d(int diasAsistidos30d) { this.diasAsistidos30d = diasAsistidos30d; }
    public int getRachaActual() { return rachaActual; }
    public void setRachaActual(int rachaActual) { this.rachaActual = rachaActual; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public LocalDate getFechaActivacionMembresia() { return fechaActivacionMembresia; }
    public void setFechaActivacionMembresia(LocalDate fechaActivacionMembresia) { this.fechaActivacionMembresia = fechaActivacionMembresia; }
    public LocalDate getFechaExpiracionMembresia() { return fechaExpiracionMembresia; }
    public void setFechaExpiracionMembresia(LocalDate fechaExpiracionMembresia) { this.fechaExpiracionMembresia = fechaExpiracionMembresia; }
    public int getClasesConsumidasEsteMes() { return clasesConsumidasEsteMes; }
    public void setClasesConsumidasEsteMes(int clasesConsumidasEsteMes) { this.clasesConsumidasEsteMes = clasesConsumidasEsteMes; }
    public LocalDateTime getBloqueoHasta() { return bloqueoHasta; }
    public void setBloqueoHasta(LocalDateTime bloqueoHasta) { this.bloqueoHasta = bloqueoHasta; }
}
