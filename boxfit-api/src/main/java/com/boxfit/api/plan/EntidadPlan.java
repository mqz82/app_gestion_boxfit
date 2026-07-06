package com.boxfit.api.plan;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "planes")
public class EntidadPlan extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "precio", nullable = false)
    private BigDecimal precio = BigDecimal.ZERO;

    @Column(name = "clases_por_mes", nullable = false)
    private int clasesPorMes;

    @Column(name = "dias_duracion", nullable = false)
    private int diasDuracion = 30;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo = "MENSUAL";

    @Column(name = "es_ilimitado", nullable = false)
    private boolean esIlimitado = false;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "beneficios", columnDefinition = "TEXT")
    private String beneficios = "[]";

    @Column(name = "es_trial", nullable = false)
    private boolean esTrial = false;

    @ManyToMany
    @JoinTable(
        name = "planes_horarios",
        joinColumns = @JoinColumn(name = "plan_id"),
        inverseJoinColumns = @JoinColumn(name = "horario_id")
    )
    private List<EntidadHorario> horarios = new ArrayList<>();

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getClasesPorMes() { return clasesPorMes; }
    public void setClasesPorMes(int clasesPorMes) { this.clasesPorMes = clasesPorMes; }
    public int getDiasDuracion() { return diasDuracion; }
    public void setDiasDuracion(int diasDuracion) { this.diasDuracion = diasDuracion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isEsIlimitado() { return esIlimitado; }
    public void setEsIlimitado(boolean esIlimitado) { this.esIlimitado = esIlimitado; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getBeneficios() { return beneficios; }
    public void setBeneficios(String beneficios) { this.beneficios = beneficios; }
    public boolean isEsTrial() { return esTrial; }
    public void setEsTrial(boolean esTrial) { this.esTrial = esTrial; }
    public List<EntidadHorario> getHorarios() { return horarios; }
    public void setHorarios(List<EntidadHorario> horarios) { this.horarios = horarios; }
}
