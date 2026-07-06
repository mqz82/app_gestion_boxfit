package com.boxfit.api.reserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class RespuestaTurnoDia {

    private UUID claseId;
    private String nombreClase;
    private String diaSemana;
    private LocalTime hora;
    private LocalDate fecha;
    private int cupo;
    private int reservasConfirmadas;
    private int reservasPendientes;
    private List<DetalleReserva> reservas;
    
    // Campos para el miembro actual
    private String estadoMiReserva; // "NO_INSCRITO", "RESERVADO", "EN_LISTA_ESPERA"
    private UUID miReservaId;
    
    private int enListaEspera;
    private int capacidadListaEspera;
    private UUID horarioId;

    public UUID getClaseId() { return claseId; }
    public void setClaseId(UUID claseId) { this.claseId = claseId; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getCupo() { return cupo; }
    public void setCupo(int cupo) { this.cupo = cupo; }
    public int getReservasConfirmadas() { return reservasConfirmadas; }
    public void setReservasConfirmadas(int reservasConfirmadas) { this.reservasConfirmadas = reservasConfirmadas; }
    public int getReservasPendientes() { return reservasPendientes; }
    public void setReservasPendientes(int reservasPendientes) { this.reservasPendientes = reservasPendientes; }
    public List<DetalleReserva> getReservas() { return reservas; }
    public void setReservas(List<DetalleReserva> reservas) { this.reservas = reservas; }
    public String getEstadoMiReserva() { return estadoMiReserva; }
    public void setEstadoMiReserva(String estadoMiReserva) { this.estadoMiReserva = estadoMiReserva; }
    public UUID getMiReservaId() { return miReservaId; }
    public void setMiReservaId(UUID miReservaId) { this.miReservaId = miReservaId; }
    public int getEnListaEspera() { return enListaEspera; }
    public void setEnListaEspera(int enListaEspera) { this.enListaEspera = enListaEspera; }
    public int getCapacidadListaEspera() { return capacidadListaEspera; }
    public void setCapacidadListaEspera(int capacidadListaEspera) { this.capacidadListaEspera = capacidadListaEspera; }
    public UUID getHorarioId() { return horarioId; }
    public void setHorarioId(UUID horarioId) { this.horarioId = horarioId; }


    public static class DetalleReserva {
        private UUID id;
        private UUID miembroId;
        private String miembroNombre;
        private String miembroApellido;
        private String estado;

        public DetalleReserva(UUID id, UUID miembroId, String nombre, String apellido, String estado) {
            this.id = id;
            this.miembroId = miembroId;
            this.miembroNombre = nombre;
            this.miembroApellido = apellido;
            this.estado = estado;
        }

        public UUID getId() { return id; }
        public UUID getMiembroId() { return miembroId; }
        public String getMiembroNombre() { return miembroNombre; }
        public String getMiembroApellido() { return miembroApellido; }
        public String getEstado() { return estado; }
    }
}
