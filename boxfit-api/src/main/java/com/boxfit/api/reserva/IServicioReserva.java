package com.boxfit.api.reserva;

import java.util.UUID;

public interface IServicioReserva {
    int contarReservasActivas(UUID claseId);
    void crearReservaDesdeListaEspera(UUID miembroId, UUID claseId);
}
