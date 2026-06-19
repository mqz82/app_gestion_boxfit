package com.boxfit.api.encuesta;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "encuestas")
public class EntidadEncuesta extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preguntas", columnDefinition = "jsonb")
    private List<PreguntaEntidad> preguntas = new ArrayList<>();

    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public List<PreguntaEntidad> getPreguntas() { return preguntas; }
    public void setPreguntas(List<PreguntaEntidad> preguntas) { this.preguntas = preguntas; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public static class PreguntaEntidad {
        private String texto;
        private String tipo;

        public String getTexto() { return texto; }
        public void setTexto(String texto) { this.texto = texto; }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
    }
}
