package com.boxfit.api.horario;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "horarios")
public class EntidadHorario extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "dia_semana", nullable = false, length = 10)
    private String diaSemana;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @Column(name = "nombre_clase", nullable = false, length = 100)
    private String nombreClase;

    @Column(name = "cupo", nullable = false)
    private int cupo = 15;

    @Column(name = "capacidad_lista_espera", nullable = false)
    private int capacidadListaEspera = 5;

    @Column(name = "entrenador_id")
    private UUID entrenadorId;

    @Column(name = "nivel", length = 20)
    private String nivel;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
    public int getCupo() { return cupo; }
    public void setCupo(int cupo) { this.cupo = cupo; }
    public int getCapacidadListaEspera() { return capacidadListaEspera; }
    public void setCapacidadListaEspera(int capacidadListaEspera) { this.capacidadListaEspera = capacidadListaEspera; }
    public UUID getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(UUID entrenadorId) { this.entrenadorId = entrenadorId; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
