package com.boxfit.api.encuesta.dto;

import java.util.List;

public class SolicitudResponderEncuesta {

    private List<RespuestaItemDto> respuestas;

    public List<RespuestaItemDto> getRespuestas() { return respuestas; }
    public void setRespuestas(List<RespuestaItemDto> respuestas) { this.respuestas = respuestas; }

    public static class RespuestaItemDto {
        private int preguntaIdx;
        private String valor;

        public int getPreguntaIdx() { return preguntaIdx; }
        public void setPreguntaIdx(int preguntaIdx) { this.preguntaIdx = preguntaIdx; }
        public String getValor() { return valor; }
        public void setValor(String valor) { this.valor = valor; }
    }
}
