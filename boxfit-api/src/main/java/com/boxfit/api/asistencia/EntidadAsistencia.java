package com.boxfit.api.asistencia;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "asistencias")
public class EntidadAsistencia extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "clase_id", nullable = false)
    private UUID claseId;

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @Column(name = "membresia_id", nullable = false)
    private UUID membresiaId;

    @Column(name = "fecha_checkin", nullable = false)
    private LocalDateTime fechaCheckin;

    @Column(name = "estado", nullable = false, length = 25)
    private String estado;

    @Column(name = "origen", nullable = false, length = 25)
    private String origen;

    @Column(name = "reserva_id")
    private UUID reservaId;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getClaseId() { return claseId; }
    public void setClaseId(UUID claseId) { this.claseId = claseId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getMembresiaId() { return membresiaId; }
    public void setMembresiaId(UUID membresiaId) { this.membresiaId = membresiaId; }
    public LocalDateTime getFechaCheckin() { return fechaCheckin; }
    public void setFechaCheckin(LocalDateTime fechaCheckin) { this.fechaCheckin = fechaCheckin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public UUID getReservaId() { return reservaId; }
    public void setReservaId(UUID reservaId) { this.reservaId = reservaId; }
}
