package com.boxfit.api.logro;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "logros")
public class EntidadLogro extends EntidadBase {

    @Column(name = "gimnasio_id")
    private UUID gimnasioId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "icono", length = 50)
    private String icono;

    @Column(name = "tipo", nullable = false, length = 15)
    private String tipo;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "condicion", columnDefinition = "jsonb")
    private Map<String, Object> condicion;

    public UUID getGimnasioId() { return gimnasioId; }
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Map<String, Object> getCondicion() { return condicion; }
    public void setCondicion(Map<String, Object> condicion) { this.condicion = condicion; }
}
