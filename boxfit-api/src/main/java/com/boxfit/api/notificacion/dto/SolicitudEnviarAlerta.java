package com.boxfit.api.notificacion.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class SolicitudEnviarAlerta {

    private UUID miembroId;

    @NotBlank
    private String asunto;

    @NotBlank
    private String mensaje;

    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
