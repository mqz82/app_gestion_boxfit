package com.boxfit.api.planessaas;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "planes_saas")
public class EntidadPlanSaaS extends EntidadBase {

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioMensual;

    @Column(name = "limite_miembros", nullable = false)
    private int limiteMiembros;

    @Column(name = "permite_reportes_avanzados", nullable = false)
    private boolean permiteReportesAvanzados;

    @Column(name = "permite_whatsapp_cobranza", nullable = false)
    private boolean permiteWhatsappCobranza;

    @Column(name = "permite_exportaciones", nullable = false)
    private boolean permiteExportaciones;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "orden", nullable = false)
    private int orden = 0;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(BigDecimal precioMensual) {
        this.precioMensual = precioMensual;
    }

    public int getLimiteMiembros() {
        return limiteMiembros;
    }

    public void setLimiteMiembros(int limiteMiembros) {
        this.limiteMiembros = limiteMiembros;
    }

    public boolean isPermiteReportesAvanzados() {
        return permiteReportesAvanzados;
    }

    public void setPermiteReportesAvanzados(boolean permiteReportesAvanzados) {
        this.permiteReportesAvanzados = permiteReportesAvanzados;
    }

    public boolean isPermiteWhatsappCobranza() {
        return permiteWhatsappCobranza;
    }

    public void setPermiteWhatsappCobranza(boolean permiteWhatsappCobranza) {
        this.permiteWhatsappCobranza = permiteWhatsappCobranza;
    }

    public boolean isPermiteExportaciones() {
        return permiteExportaciones;
    }

    public void setPermiteExportaciones(boolean permiteExportaciones) {
        this.permiteExportaciones = permiteExportaciones;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }
}
