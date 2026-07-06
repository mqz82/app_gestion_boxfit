package com.boxfit.api.pagogimnasio;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioPagoGimnasio {

    private final RepositorioPagoGimnasio repositorioPagoGimnasio;
    private final RepositorioGimnasio repositorioGimnasio;

    public ServicioPagoGimnasio(RepositorioPagoGimnasio repositorioPagoGimnasio,
                                RepositorioGimnasio repositorioGimnasio) {
        this.repositorioPagoGimnasio = repositorioPagoGimnasio;
        this.repositorioGimnasio = repositorioGimnasio;
    }

    @Transactional
    public EntidadPagoGimnasio registrarPago(SolicitudPagoGimnasio solicitud) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(solicitud.getGimnasioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        EntidadPagoGimnasio pago = new EntidadPagoGimnasio();
        pago.setGimnasioId(solicitud.getGimnasioId());
        pago.setPlan(solicitud.getPlan());
        pago.setMonto(solicitud.getMonto());
        pago.setFecha(solicitud.getFecha());
        pago.setPeriodoInicio(solicitud.getPeriodoInicio());
        pago.setPeriodoFin(solicitud.getPeriodoFin());
        pago.setMetodoPago(solicitud.getMetodoPago());
        pago.setComprobanteUrl(solicitud.getComprobanteUrl());

        return repositorioPagoGimnasio.save(pago);
    }

    public List<EntidadPagoGimnasio> listarPorGimnasio(UUID gimnasioId) {
        return repositorioPagoGimnasio.findByGimnasioIdOrderByPeriodoFinDesc(gimnasioId);
    }
}
