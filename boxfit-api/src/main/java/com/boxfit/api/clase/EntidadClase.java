package com.boxfit.api.clase;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "clases")
public class EntidadClase extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "horario_id", nullable = false)
    private UUID horarioId;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "entrenador_id")
    private UUID entrenadorId;

    @Column(name = "cupo", nullable = false)
    private Integer cupo;

    @Column(name = "capacidad_lista_espera", nullable = false)
    private Integer capacidadListaEspera;

    @Column(name = "estado", nullable = false, length = 25)
    private String estado;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getHorarioId() { return horarioId; }
    public void setHorarioId(UUID horarioId) { this.horarioId = horarioId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public UUID getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(UUID entrenadorId) { this.entrenadorId = entrenadorId; }
    public Integer getCupo() { return cupo; }
    public void setCupo(Integer cupo) { this.cupo = cupo; }
    public Integer getCapacidadListaEspera() { return capacidadListaEspera; }
    public void setCapacidadListaEspera(Integer capacidadListaEspera) { this.capacidadListaEspera = capacidadListaEspera; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
