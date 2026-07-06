package com.boxfit.api.pago.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class RespuestaIngresosMes {

    private BigDecimal total;
    private long cantidad;
    private Map<String, BigDecimal> porMetodo;
    private long morososCount;

    public RespuestaIngresosMes() {
        this.total = BigDecimal.ZERO;
        this.cantidad = 0;
        this.porMetodo = new HashMap<>();
        this.morososCount = 0;
    }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public long getCantidad() { return cantidad; }
    public void setCantidad(long cantidad) { this.cantidad = cantidad; }
    public Map<String, BigDecimal> getPorMetodo() { return porMetodo; }
    public void setPorMetodo(Map<String, BigDecimal> porMetodo) { this.porMetodo = porMetodo; }
    public long getMorososCount() { return morososCount; }
    public void setMorososCount(long morososCount) { this.morososCount = morososCount; }
}
