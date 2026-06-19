package com.boxfit.api.notificacion;

import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ServicioNotificacion {

    private final RepositorioMiembro repositorioMiembro;
    private final String apiKey;
    private final String remitente;

    public ServicioNotificacion(
            RepositorioMiembro repositorioMiembro,
            @Value("${resend.api-key}") String apiKey,
            @Value("${resend.remitente:BoxFit <alerta@boxfit.app>}") String remitente) {
        this.repositorioMiembro = repositorioMiembro;
        this.apiKey = apiKey;
        this.remitente = remitente;
    }

    public void enviarAlertaMiembro(UUID miembroId, String asunto, String mensaje) {
        EntidadMiembro miembro = repositorioMiembro.findById(miembroId)
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));

        if (miembro.getCorreo() == null || miembro.getCorreo().isBlank()) {
            throw new RuntimeException("El miembro no tiene correo registrado");
        }

        Resend resend = new Resend(apiKey);

        CreateEmailOptions options = CreateEmailOptions.builder()
                .from(remitente)
                .to(miembro.getCorreo())
                .subject(asunto)
                .text(mensaje)
                .build();

        try {
            CreateEmailResponse response = resend.emails().send(options);
        } catch (ResendException e) {
            throw new RuntimeException("Error al enviar email: " + e.getMessage());
        }
    }
}
