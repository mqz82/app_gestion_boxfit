package com.boxfit.api.encuesta;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "encuestas_respuestas")
public class EntidadEncuestaRespuesta extends EntidadBase {

    @Column(name = "encuesta_id", nullable = false)
    private UUID encuestaId;

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "respuestas", columnDefinition = "jsonb")
    private List<RespuestaItem> respuestas = new ArrayList<>();

    @Column(name = "respondida_en", nullable = false)
    private LocalDateTime respondidaEn;

    public UUID getEncuestaId() { return encuestaId; }
    public void setEncuestaId(UUID encuestaId) { this.encuestaId = encuestaId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public List<RespuestaItem> getRespuestas() { return respuestas; }
    public void setRespuestas(List<RespuestaItem> respuestas) { this.respuestas = respuestas; }
    public LocalDateTime getRespondidaEn() { return respondidaEn; }
    public void setRespondidaEn(LocalDateTime respondidaEn) { this.respondidaEn = respondidaEn; }

    public static class RespuestaItem {
        private int preguntaIdx;
        private String valor;

        public int getPreguntaIdx() { return preguntaIdx; }
        public void setPreguntaIdx(int preguntaIdx) { this.preguntaIdx = preguntaIdx; }
        public String getValor() { return valor; }
        public void setValor(String valor) { this.valor = valor; }
    }
}
