package com.boxfit.api.gimnasio;

import java.util.UUID;

public class ContextoGimnasio {

    private static final ThreadLocal<UUID> CONTEXTO = new ThreadLocal<>();

    public static void establecerGimnasioId(UUID gimnasioId) {
        CONTEXTO.set(gimnasioId);
    }

    public static UUID obtenerGimnasioId() {
        return CONTEXTO.get();
    }

    public static void limpiar() {
        CONTEXTO.remove();
    }
}
