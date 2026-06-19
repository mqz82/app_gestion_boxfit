package com.boxfit.api.rutina;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rutinas")
public class EntidadRutina extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "tipo_wod", nullable = false, length = 20)
    private String tipoWod;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ejercicios", columnDefinition = "jsonb")
    private List<EjercicioEntidad> ejercicios = new ArrayList<>();

    @Column(name = "url_video", length = 500)
    private String urlVideo;

    @Column(name = "fecha_programada")
    private LocalDate fechaProgramada;

    @Column(name = "entrenador_id")
    private UUID entrenadorId;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipoWod() { return tipoWod; }
    public void setTipoWod(String tipoWod) { this.tipoWod = tipoWod; }
    public List<EjercicioEntidad> getEjercicios() { return ejercicios; }
    public void setEjercicios(List<EjercicioEntidad> ejercicios) { this.ejercicios = ejercicios; }
    public String getUrlVideo() { return urlVideo; }
    public void setUrlVideo(String urlVideo) { this.urlVideo = urlVideo; }
    public LocalDate getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDate fechaProgramada) { this.fechaProgramada = fechaProgramada; }
    public UUID getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(UUID entrenadorId) { this.entrenadorId = entrenadorId; }

    public static class EjercicioEntidad {
        private String nombre;
        private int repeticiones;
        private double peso;
        private String notas;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getRepeticiones() { return repeticiones; }
        public void setRepeticiones(int repeticiones) { this.repeticiones = repeticiones; }
        public double getPeso() { return peso; }
        public void setPeso(double peso) { this.peso = peso; }
        public String getNotas() { return notas; }
        public void setNotas(String notas) { this.notas = notas; }
    }
}
