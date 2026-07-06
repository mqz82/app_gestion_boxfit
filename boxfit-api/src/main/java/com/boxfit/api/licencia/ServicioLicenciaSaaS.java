package com.boxfit.api.licencia;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.pagogimnasio.EntidadPagoGimnasio;
import com.boxfit.api.pagogimnasio.RepositorioPagoGimnasio;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ServicioLicenciaSaaS {

    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioPagoGimnasio repositorioPagoGimnasio;

    public ServicioLicenciaSaaS(RepositorioGimnasio repositorioGimnasio,
                                RepositorioPagoGimnasio repositorioPagoGimnasio) {
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioPagoGimnasio = repositorioPagoGimnasio;
    }

    public boolean puedeOperar(UUID gimnasioId) {
        EntidadGimnasio gimnasio = obtenerGimnasio(gimnasioId);
        if (gimnasio.isSuspendido()) {
            return false;
        }
        return esTrialActivo(gimnasio) || esPagoVigente(gimnasioId);
    }

    public boolean esReportesAvanzadosPermitido(UUID gimnasioId) {
        if (!puedeOperar(gimnasioId)) {
            return false;
        }
        EntidadGimnasio gimnasio = obtenerGimnasio(gimnasioId);
        return gimnasio.getPlanSaaS() != null && gimnasio.getPlanSaaS().isPermiteReportesAvanzados();
    }

    public int limiteMiembros(UUID gimnasioId) {
        EntidadGimnasio gimnasio = obtenerGimnasio(gimnasioId);
        if (gimnasio.getPlanSaaS() != null) {
            return gimnasio.getPlanSaaS().getLimiteMiembros();
        }
        return gimnasio.getLimiteMiembros();
    }

    public boolean esPagoVigente(UUID gimnasioId) {
        return repositorioPagoGimnasio
                .findFirstByGimnasioIdAndPeriodoFinGreaterThanEqualOrderByPeriodoFinDesc(gimnasioId, LocalDate.now())
                .isPresent();
    }

    public boolean esTrialActivo(EntidadGimnasio gimnasio) {
        return gimnasio.getFechaTrialExpiracion() != null && !gimnasio.getFechaTrialExpiracion().isBefore(LocalDate.now());
    }

    public boolean esMoroso(UUID gimnasioId) {
        EntidadGimnasio gimnasio = obtenerGimnasio(gimnasioId);
        if (gimnasio.isSuspendido()) {
            return true;
        }
        return !esTrialActivo(gimnasio) && !esPagoVigente(gimnasioId);
    }

    public BigDecimal calcularMRR() {
        List<EntidadGimnasio> gimnasios = repositorioGimnasio.findByActivoTrue();
        return gimnasios.stream()
                .filter(g -> !g.isSuspendido())
                .filter(g -> esPagoVigente(g.getId()))
                .map(g -> g.getPlanSaaS().getPrecioMensual())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> calcularMRRPorPlan() {
        List<EntidadGimnasio> gimnasios = repositorioGimnasio.findByActivoTrue();
        Map<String, BigDecimal> mrrPorPlan = new java.util.LinkedHashMap<>();
        for (EntidadGimnasio g : gimnasios) {
            if (g.isSuspendido() || !esPagoVigente(g.getId()) || g.getPlanSaaS() == null) {
                continue;
            }
            String codigo = g.getPlanSaaS().getCodigo();
            mrrPorPlan.merge(codigo, g.getPlanSaaS().getPrecioMensual(), BigDecimal::add);
        }
        return mrrPorPlan;
    }

    public BigDecimal calcularARR() {
        return calcularMRR().multiply(BigDecimal.valueOf(12));
    }

    public BigDecimal calcularIngresosAcumulados() {
        return repositorioPagoGimnasio.sumarIngresosAcumulados();
    }

    public double calcularConversionTrialPago() {
        long conTrial = repositorioGimnasio.countByFechaTrialExpiracionIsNotNull();
        if (conTrial == 0) {
            return 0.0;
        }
        long conPago = repositorioGimnasio.countConPagosYTrial();
        return (double) conPago / conTrial * 100.0;
    }

    public List<Map<String, Object>> boxesCreadosPorMes() {
        return repositorioGimnasio.contarCreadosPorMes();
    }

    private EntidadGimnasio obtenerGimnasio(UUID gimnasioId) {
        return repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
    }
}
