package com.boxfit.api.encuesta.dto;

import jakarta.validation.constraints.NotBlank;

public class PreguntaDto {

    @NotBlank
    private String texto;

    @NotBlank
    private String tipo;

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
