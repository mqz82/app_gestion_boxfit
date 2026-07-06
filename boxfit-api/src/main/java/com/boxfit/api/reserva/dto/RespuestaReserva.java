package com.boxfit.api.reserva.dto;

import com.boxfit.api.reserva.EntidadReserva;
import com.boxfit.api.reserva.EstadoReserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class RespuestaReserva {

    private UUID id;
    private UUID miembroId;
    private String miembroNombre;
    private String miembroApellido;
    private UUID claseId;
    private String horarioNombre;
    private String diaSemana;
    private LocalTime hora;
    private LocalDate fecha;
    private String estado;
    private int reservasActuales;
    private int cupoMaximo;

    public static RespuestaReserva desdeListaEspera(UUID miembroId, String nombre, String apellido,
            String horarioNombre, String diaSemana, LocalTime hora, int cupoMaximo, LocalDate fecha) {
        RespuestaReserva res = new RespuestaReserva();
        res.miembroId = miembroId;
        res.miembroNombre = nombre;
        res.miembroApellido = apellido;
        res.horarioNombre = horarioNombre;
        res.diaSemana = diaSemana;
        res.hora = hora;
        res.fecha = fecha;
        res.estado = "EN_LISTA_ESPERA";
        res.reservasActuales = cupoMaximo;
        res.cupoMaximo = cupoMaximo;
        return res;
    }

    public static RespuestaReserva desdeEntidad(EntidadReserva r, String nombre, String apellido,
            String horarioNombre, String diaSemana, LocalTime hora, int reservasActuales, int cupoMaximo, LocalDate fecha) {
        RespuestaReserva res = new RespuestaReserva();
        res.id = r.getId();
        res.miembroId = r.getMiembroId();
        res.miembroNombre = nombre;
        res.miembroApellido = apellido;
        res.claseId = r.getClaseId();
        res.horarioNombre = horarioNombre;
        res.diaSemana = diaSemana;
        res.hora = hora;
        res.fecha = fecha;
        res.estado = r.getEstado().name();
        res.reservasActuales = reservasActuales;
        res.cupoMaximo = cupoMaximo;
        return res;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public String getMiembroNombre() { return miembroNombre; }
    public void setMiembroNombre(String miembroNombre) { this.miembroNombre = miembroNombre; }
    public String getMiembroApellido() { return miembroApellido; }
    public void setMiembroApellido(String miembroApellido) { this.miembroApellido = miembroApellido; }
    public UUID getClaseId() { return claseId; }
    public void setClaseId(UUID claseId) { this.claseId = claseId; }
    public String getHorarioNombre() { return horarioNombre; }
    public void setHorarioNombre(String horarioNombre) { this.horarioNombre = horarioNombre; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getReservasActuales() { return reservasActuales; }
    public void setReservasActuales(int reservasActuales) { this.reservasActuales = reservasActuales; }
    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }
}
