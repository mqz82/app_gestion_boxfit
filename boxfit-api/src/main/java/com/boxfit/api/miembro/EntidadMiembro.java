package com.boxfit.api.miembro;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "miembros")
public class EntidadMiembro extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @Column(name = "correo", length = 255)
    private String correo;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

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

    @Column(name = "fecha_expiracion_membresia")
    private LocalDate fechaExpiracionMembresia;

    @Column(name = "plan_membresia", length = 20)
    private String planMembresia = "MENSUAL";

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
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
    public LocalDate getFechaExpiracionMembresia() { return fechaExpiracionMembresia; }
    public void setFechaExpiracionMembresia(LocalDate fechaExpiracionMembresia) { this.fechaExpiracionMembresia = fechaExpiracionMembresia; }
    public String getPlanMembresia() { return planMembresia; }
    public void setPlanMembresia(String planMembresia) { this.planMembresia = planMembresia; }
}
