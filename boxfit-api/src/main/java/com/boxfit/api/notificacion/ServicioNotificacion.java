package com.boxfit.api.notificacion;

import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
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
    private final RepositorioPersona repositorioPersona;
    private final String apiKey;
    private final String remitente;

    public ServicioNotificacion(
            RepositorioMiembro repositorioMiembro,
            RepositorioPersona repositorioPersona,
            @Value("${resend.api-key}") String apiKey,
            @Value("${resend.remitente:BoxFit <alerta@boxfit.app>}") String remitente) {
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioPersona = repositorioPersona;
        this.apiKey = apiKey;
        this.remitente = remitente;
    }

    public void enviarAlertaMiembro(UUID miembroId, String asunto, String mensaje) {
        EntidadMiembro miembro = repositorioMiembro.findById(miembroId)
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));

        String correo = obtenerCorreoMiembro(miembro);
        if (correo == null || correo.isBlank()) {
            throw new RuntimeException("El miembro no tiene correo registrado");
        }

        enviarEmail(correo, asunto, mensaje);
    }

    private String obtenerCorreoMiembro(EntidadMiembro miembro) {
        EntidadPersona persona = repositorioPersona.findById(miembro.getPersonaId()).orElse(null);
        if (persona != null && persona.getCorreo() != null && !persona.getCorreo().isBlank()) {
            return persona.getCorreo();
        }
        return null;
    }

    public void enviarEmail(String destinatario, String asunto, String mensaje) {
        if (destinatario == null || destinatario.isBlank()) {
            throw new RuntimeException("El destinatario no tiene correo registrado");
        }

        Resend resend = new Resend(apiKey);

        CreateEmailOptions options = CreateEmailOptions.builder()
                .from(remitente)
                .to(destinatario)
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
