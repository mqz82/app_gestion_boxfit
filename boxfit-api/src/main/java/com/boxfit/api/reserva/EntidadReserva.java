package com.boxfit.api.reserva;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "reservas")
public class EntidadReserva extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @Column(name = "clase_id", nullable = false)
    private UUID claseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 25)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getClaseId() { return claseId; }
    public void setClaseId(UUID claseId) { this.claseId = claseId; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
}
