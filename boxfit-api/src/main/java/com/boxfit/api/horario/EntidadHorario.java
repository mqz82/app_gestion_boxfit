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
}
