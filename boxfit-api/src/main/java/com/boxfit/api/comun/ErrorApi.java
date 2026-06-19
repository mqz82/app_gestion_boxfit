package com.boxfit.api.comun;

import java.time.LocalDateTime;

public class ErrorApi {

    private String codigo;
    private String mensaje;
    private Object detalles;
    private LocalDateTime marcaTiempo;

    public ErrorApi(String codigo, String mensaje, Object detalles) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.detalles = detalles;
        this.marcaTiempo = LocalDateTime.now();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Object getDetalles() {
        return detalles;
    }

    public LocalDateTime getMarcaTiempo() {
        return marcaTiempo;
    }
}
