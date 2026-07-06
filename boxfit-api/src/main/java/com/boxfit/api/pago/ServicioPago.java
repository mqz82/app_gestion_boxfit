package com.boxfit.api.pago;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.EstadoInvalidoException;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.pago.dto.RespuestaIngresosMes;
import com.boxfit.api.pago.dto.RespuestaMoroso;
import com.boxfit.api.pago.dto.RespuestaPago;
import com.boxfit.api.pago.dto.SolicitudCrearPago;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ServicioPago {

    private final RepositorioPago repositorioPago;
    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioGimnasio repositorioGimnasio;
    private final IServicioMembresia servicioMembresia;
    private final com.boxfit.api.miembro.ServicioMiembro servicioMiembro;

    public ServicioPago(RepositorioPago repositorioPago,
                        RepositorioMiembro repositorioMiembro,
                        RepositorioPersona repositorioPersona,
                        RepositorioGimnasio repositorioGimnasio,
                        IServicioMembresia servicioMembresia,
                        com.boxfit.api.miembro.ServicioMiembro servicioMiembro) {
        this.repositorioPago = repositorioPago;
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioPersona = repositorioPersona;
        this.repositorioGimnasio = repositorioGimnasio;
        this.servicioMembresia = servicioMembresia;
        this.servicioMiembro = servicioMiembro;
    }

    @Transactional
    public RespuestaPago crearPago(SolicitudCrearPago solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(solicitud.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        EntidadPago pago = new EntidadPago();
        pago.setGimnasioId(gimnasioId);
        pago.setMiembroId(miembro.getId());
        pago.setMonto(solicitud.getMonto());
        pago.setFecha(solicitud.getFecha());
        pago.setMetodoPago(solicitud.getMetodoPago() != null ? solicitud.getMetodoPago() : "EFECTIVO");
        pago.setDescripcion(solicitud.getDescripcion());
        pago.setPlanId(solicitud.getPlanId());
        pago.setPeriodoInicio(solicitud.getPeriodoInicio());
        pago.setPeriodoFin(solicitud.getPeriodoFin());
        pago.setReferencia(solicitud.getReferencia());
        pago.setEstado(solicitud.isPendiente() ? "PENDIENTE" : "PAGADO");

        repositorioPago.save(pago);

        if (!solicitud.isPendiente() && solicitud.getPlanId() != null) {
            crearMembresiaDesdePago(miembro.getId(), solicitud.getPlanId(), pago);
        }

        String[] nombreApellido = obtenerNombreApellido(miembro);
        return RespuestaPago.desdeEntidad(pago, nombreApellido[0], nombreApellido[1]);
    }

    @Transactional
    public RespuestaPago marcarPagado(UUID pagoId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPago pago = repositorioPago.findByIdAndGimnasioId(pagoId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));

        if (!"PENDIENTE".equals(pago.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden confirmar pagos pendientes (estado actual: " + pago.getEstado() + ")");
        }

        pago.setEstado("PAGADO");
        repositorioPago.save(pago);

        if (pago.getPlanId() != null) {
            crearMembresiaDesdePago(pago.getMiembroId(), pago.getPlanId(), pago);
        }

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(pago.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        String[] nombreApellido = obtenerNombreApellido(miembro);
        return RespuestaPago.desdeEntidad(pago, nombreApellido[0], nombreApellido[1]);
    }

    @Transactional
    public RespuestaPago marcarRechazado(UUID pagoId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPago pago = repositorioPago.findByIdAndGimnasioId(pagoId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));

        if (!"PENDIENTE".equals(pago.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden rechazar pagos pendientes (estado actual: " + pago.getEstado() + ")");
        }

        pago.setEstado("RECHAZADO");
        repositorioPago.save(pago);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(pago.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        String[] nombreApellido = obtenerNombreApellido(miembro);
        return RespuestaPago.desdeEntidad(pago, nombreApellido[0], nombreApellido[1]);
    }

    @Transactional
    public RespuestaPago marcarReembolsado(UUID pagoId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPago pago = repositorioPago.findByIdAndGimnasioId(pagoId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));

        if (!"PAGADO".equals(pago.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden reembolsar pagos confirmados (estado actual: " + pago.getEstado() + ")");
        }

        pago.setEstado("REEMBOLSADO");
        repositorioPago.save(pago);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(pago.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        String[] nombreApellido = obtenerNombreApellido(miembro);
        return RespuestaPago.desdeEntidad(pago, nombreApellido[0], nombreApellido[1]);
    }

    private void crearMembresiaDesdePago(UUID miembroId, UUID planId, EntidadPago pago) {
        SolicitudCrearMembresia solicitud = new SolicitudCrearMembresia();
        solicitud.setPlanId(planId);
        solicitud.setFechaInicio(pago.getFecha());
        solicitud.setPagoId(pago.getId());
        servicioMembresia.crearMembresia(miembroId, solicitud);
        pago.setMembresiaId(servicioMembresia.obtenerMembresiaVigente(miembroId)
                .map(m -> m.getId())
                .orElse(null));
        repositorioPago.save(pago);
    }

    public List<RespuestaPago> listarPagos(String mes) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate desde;
        LocalDate hasta;

        if (mes != null && !mes.isBlank()) {
            int anio = Integer.parseInt(mes.substring(0, 4));
            int mesNum = Integer.parseInt(mes.substring(5, 7));
            desde = LocalDate.of(anio, mesNum, 1);
            hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        } else {
            desde = LocalDate.now().withDayOfMonth(1);
            hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        }

        List<EntidadPago> pagos = repositorioPago.findByGimnasioIdAndFechaBetweenOrderByFechaDesc(gimnasioId, desde, hasta);
        Map<UUID, EntidadMiembro> miembros = cargarMiembrosPorPagos(pagos, gimnasioId);
        Map<UUID, EntidadPersona> personas = cargarPersonasPorMiembros(miembros.values());
        List<RespuestaPago> respuesta = new ArrayList<>();
        for (EntidadPago p : pagos) {
            EntidadMiembro m = miembros.get(p.getMiembroId());
            if (m != null) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                String[] nombreApellido = obtenerNombreApellido(persona, m);
                respuesta.add(RespuestaPago.desdeEntidad(p, nombreApellido[0], nombreApellido[1]));
            }
        }
        return respuesta;
    }

    public List<RespuestaMoroso> listarMorosos() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<RespuestaMoroso> morosos = new ArrayList<>();

        List<EntidadPago> pagosPendientes = repositorioPago.findByGimnasioIdAndEstadoIn(
                gimnasioId, List.of("PENDIENTE", "VENCIDO", "RECHAZADO"));

        Map<UUID, EntidadMiembro> miembros = cargarMiembrosPorPagos(pagosPendientes, gimnasioId);
        Map<UUID, EntidadPersona> personas = cargarPersonasPorMiembros(miembros.values());

        for (EntidadPago p : pagosPendientes) {
            EntidadMiembro m = miembros.get(p.getMiembroId());
            if (m != null) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                RespuestaMoroso moroso = new RespuestaMoroso();
                moroso.setMiembroId(m.getId());
                moroso.setNombre(obtenerNombre(persona, m));
                moroso.setApellido(obtenerApellido(persona, m));
                moroso.setCorreo(obtenerCorreo(persona, m));
                moroso.setPagoId(p.getId());
                moroso.setMonto(p.getMonto());
                moroso.setEstadoPago(p.getEstado());
                moroso.setFechaPago(p.getFecha());
                morosos.add(moroso);
            }
        }
        return morosos;
    }

    public RespuestaIngresosMes obtenerIngresosMes(String mes) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate desde;
        LocalDate hasta;

        if (mes != null && !mes.isBlank()) {
            int anio = Integer.parseInt(mes.substring(0, 4));
            int mesNum = Integer.parseInt(mes.substring(5, 7));
            desde = LocalDate.of(anio, mesNum, 1);
            hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        } else {
            desde = LocalDate.now().withDayOfMonth(1);
            hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        }

        BigDecimal total = repositorioPago.sumarMontoPorRango(gimnasioId, desde, hasta);
        long cantidad = repositorioPago.countByGimnasioIdAndFechaBetween(gimnasioId, desde, hasta);

        List<Object[]> porMetodo = repositorioPago.sumarPorMetodo(gimnasioId, desde, hasta);
        RespuestaIngresosMes respuesta = new RespuestaIngresosMes();
        respuesta.setTotal(total);
        respuesta.setCantidad(cantidad);

        for (Object[] fila : porMetodo) {
            String metodo = (String) fila[0];
            BigDecimal montoMetodo = (BigDecimal) fila[1];
            respuesta.getPorMetodo().put(metodo, montoMetodo);
        }

        return respuesta;
    }

    @Transactional
    public void eliminarPago(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPago pago = repositorioPago.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));
        repositorioPago.delete(pago);
    }

    public List<RespuestaPago> listarPagosMiembroActual() {
        EntidadMiembro miembro = servicioMiembro.obtenerMiembroActual();
        List<EntidadPago> pagos = repositorioPago.findByMiembroIdOrderByFechaDesc(miembro.getId());
        String[] nombreApellido = obtenerNombreApellido(miembro);
        return pagos.stream()
                .map(p -> RespuestaPago.desdeEntidad(p, nombreApellido[0], nombreApellido[1]))
                .toList();
    }

    public byte[] generarRecibo(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPago pago = repositorioPago.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(pago.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float m = 50;
            float y = page.getMediaBox().getHeight() - m;
            int fs = 10;
            int ls = 18;

            cs.beginText(); cs.setFont(bold, 18); cs.newLineAtOffset(m, y); cs.showText("RECIBO DE PAGO"); cs.endText();
            y -= 25;

            cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
            cs.showText(gimnasio.getNombre() != null ? gimnasio.getNombre() : "BoxFit"); cs.endText();
            y -= ls;
            cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
            cs.showText("Tel: " + (gimnasio.getTelefono() != null ? gimnasio.getTelefono() : "-")); cs.endText();
            y -= ls;
            if (gimnasio.getEmailContacto() != null) {
                cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
                cs.showText("Email: " + gimnasio.getEmailContacto()); cs.endText();
                y -= ls;
            }
            y -= 10;

            cs.beginText(); cs.setFont(bold, fs); cs.newLineAtOffset(m, y);
            cs.showText("Recibo Nro: " + pago.getId().toString().substring(0, 8).toUpperCase()); cs.endText();
            y -= ls;
            cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
            cs.showText("Fecha: " + pago.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))); cs.endText();
            y -= ls;
            String[] nombreApellido = obtenerNombreApellido(miembro);
            cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
            cs.showText("Miembro: " + nombreApellido[0] + " " + nombreApellido[1]); cs.endText();
            y -= ls;
            String correo = obtenerCorreo(miembro);
            if (correo != null) {
                cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
                cs.showText("Correo: " + correo); cs.endText();
                y -= ls;
            }
            y -= 10;

            cs.beginText(); cs.setFont(bold, fs); cs.newLineAtOffset(m, y);
            cs.showText("Detalle:"); cs.endText();
            y -= ls;
            if (pago.getDescripcion() != null) {
                cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m + 10, y);
                cs.showText(pago.getDescripcion()); cs.endText();
                y -= ls;
            }
            if (pago.getPeriodoInicio() != null && pago.getPeriodoFin() != null) {
                cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m + 10, y);
                cs.showText("Periodo: " + pago.getPeriodoInicio() + " al " + pago.getPeriodoFin()); cs.endText();
                y -= ls;
            }
            y -= 10;

            cs.beginText(); cs.setFont(regular, fs); cs.newLineAtOffset(m, y);
            cs.showText("Metodo de pago: " + pago.getMetodoPago()); cs.endText();
            y -= ls;
            cs.beginText(); cs.setFont(bold, 14); cs.newLineAtOffset(m, y);
            cs.showText(String.format("Total: $%.2f", pago.getMonto())); cs.endText();
            y -= ls + 5;
            if (pago.getReferencia() != null) {
                cs.beginText(); cs.setFont(regular, 8); cs.newLineAtOffset(m, y);
                cs.showText("Ref: " + pago.getReferencia()); cs.endText();
                y -= ls;
            }

            cs.beginText(); cs.setFont(regular, 8); cs.newLineAtOffset(m, y);
            cs.showText("Estado: " + pago.getEstado()); cs.endText();

            cs.close();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar recibo PDF", e);
        }
    }

    private String[] obtenerNombreApellido(EntidadMiembro miembro) {
        EntidadPersona persona = repositorioPersona.findById(miembro.getPersonaId()).orElse(null);
        return persona != null
                ? new String[]{persona.getNombre(), persona.getApellidoPaterno()}
                : new String[]{"", ""};
    }

    private String[] obtenerNombreApellido(EntidadPersona persona, EntidadMiembro miembro) {
        return persona != null
                ? new String[]{persona.getNombre(), persona.getApellidoPaterno()}
                : new String[]{"", ""};
    }

    private String obtenerNombre(EntidadPersona persona, EntidadMiembro miembro) {
        return persona != null ? persona.getNombre() : "";
    }

    private String obtenerApellido(EntidadPersona persona, EntidadMiembro miembro) {
        return persona != null ? persona.getApellidoPaterno() : "";
    }

    private String obtenerCorreo(EntidadPersona persona, EntidadMiembro miembro) {
        return persona != null && persona.getCorreo() != null ? persona.getCorreo() : "";
    }

    private String obtenerCorreo(EntidadMiembro miembro) {
        EntidadPersona persona = repositorioPersona.findById(miembro.getPersonaId()).orElse(null);
        return persona != null && persona.getCorreo() != null ? persona.getCorreo() : "";
    }

    private Map<UUID, EntidadMiembro> cargarMiembrosPorPagos(List<EntidadPago> pagos, UUID gimnasioId) {
        List<UUID> miembroIds = pagos.stream().map(EntidadPago::getMiembroId).distinct().toList();
        return repositorioMiembro.findAllById(miembroIds).stream()
                .filter(m -> m.getGimnasioId().equals(gimnasioId))
                .collect(java.util.stream.Collectors.toMap(EntidadMiembro::getId, m -> m));
    }

    private Map<UUID, EntidadPersona> cargarPersonasPorMiembros(java.util.Collection<EntidadMiembro> miembros) {
        List<UUID> personaIds = miembros.stream()
                .map(EntidadMiembro::getPersonaId)
                .filter(id -> id != null)
                .distinct()
                .toList();
        Map<UUID, EntidadPersona> resultado = new java.util.HashMap<>();
        if (!personaIds.isEmpty()) {
            repositorioPersona.findAllById(personaIds).forEach(p -> resultado.put(p.getId(), p));
        }
        return resultado;
    }
}
