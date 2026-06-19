package com.boxfit.api.rutina.dto;

import jakarta.validation.constraints.NotBlank;

public class EjercicioDto {

    @NotBlank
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
