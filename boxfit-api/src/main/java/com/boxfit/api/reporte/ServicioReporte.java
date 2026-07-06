package com.boxfit.api.reporte;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.AccesoDenegadoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.licencia.ServicioLicenciaSaaS;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ServicioReporte {

    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioPersona repositorioPersona;
    private final EntityManager entityManager;
    private final ServicioLicenciaSaaS servicioLicenciaSaaS;
    private static final float MARGEN = 50;
    private static final float INTERLINEADO = 18;

    public ServicioReporte(RepositorioMiembro repositorioMiembro,
                           RepositorioPersona repositorioPersona,
                           EntityManager entityManager,
                           ServicioLicenciaSaaS servicioLicenciaSaaS) {
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioPersona = repositorioPersona;
        this.entityManager = entityManager;
        this.servicioLicenciaSaaS = servicioLicenciaSaaS;
    }

    private void validarReportesAvanzados() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        if (!servicioLicenciaSaaS.esReportesAvanzadosPermitido(gimnasioId)) {
            throw new AccesoDenegadoException("Tu plan no incluye reportes avanzados.");
        }
    }

    public byte[] generarReporteMiembrosRiesgo() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);
        Map<UUID, EntidadPersona> personas = cargarPersonas(miembros);

        try (PDDocument documento = new PDDocument()) {
            PDPage pagina = new PDPage();
            documento.addPage(pagina);

            PDPageContentStream contenido = new PDPageContentStream(documento, pagina);
            PDType1Font fuente = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font fuenteNegrita = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            float y = pagina.getMediaBox().getHeight() - MARGEN;

            y = escribirTexto(contenido, fuenteNegrita, 16, "BoxFit - Reporte de Miembros en Riesgo", MARGEN, y);
            y -= 5;
            y = escribirTexto(contenido, fuente, 10, "Fecha: " + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), MARGEN, y);
            y -= INTERLINEADO;

            y = escribirLineaTabla(contenido, fuenteNegrita, "Nombre", "Correo", "Score", "Ultima Asist.", "Riesgo", MARGEN, y);
            y -= 14;

            for (EntidadMiembro m : miembros) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                String nombreCompleto = persona != null ? persona.getNombreCompleto() : "-";
                String nombre = acortar(nombreCompleto, 25);
                String correo = acortar(persona != null && persona.getCorreo() != null ? persona.getCorreo() : "-", 25);
                String score = m.getScoreRiesgo() != null ? String.valueOf(m.getScoreRiesgo()) : "N/A";
                String ultima = m.getUltimaAsistencia() != null ? m.getUltimaAsistencia().toString() : "-";
                String nivel = obtenerNivelRiesgo(m.getScoreRiesgo());

                y = escribirLineaTabla(contenido, fuente, nombre, correo, score, ultima, nivel, MARGEN, y);
                y -= 14;

                if (y < MARGEN) {
                    contenido.close();
                    pagina = new PDPage();
                    documento.addPage(pagina);
                    contenido = new PDPageContentStream(documento, pagina);
                    y = pagina.getMediaBox().getHeight() - MARGEN;
                }
            }

            contenido.close();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            documento.save(baos);
            documento.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar PDF: " + e.getMessage());
        }
    }

    public byte[] generarReporteCompleto() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);
        Map<UUID, EntidadPersona> personas = cargarPersonas(miembros);

        try (PDDocument documento = new PDDocument()) {
            PDPage pagina = new PDPage();
            documento.addPage(pagina);

            PDPageContentStream contenido = new PDPageContentStream(documento, pagina);
            PDType1Font fuente = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font fuenteNegrita = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            float y = pagina.getMediaBox().getHeight() - MARGEN;

            y = escribirTexto(contenido, fuenteNegrita, 16, "BoxFit - Reporte Completo del Gimnasio", MARGEN, y);
            y -= 5;
            y = escribirTexto(contenido, fuente, 10, "Fecha: " + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), MARGEN, y);
            y -= INTERLINEADO;

            long enRiesgo = miembros.stream().filter(m -> m.getScoreRiesgo() != null && m.getScoreRiesgo() < 30).count();
            double promedioAsistencia = miembros.stream().mapToInt(EntidadMiembro::getDiasAsistidos30d).average().orElse(0);

            y = escribirTexto(contenido, fuenteNegrita, 11, "Resumen:", MARGEN, y);
            y = escribirTexto(contenido, fuente, 10, "Total miembros activos: " + miembros.size(), MARGEN + 10, y);
            y = escribirTexto(contenido, fuente, 10, "Miembros en riesgo (score < 30): " + enRiesgo, MARGEN + 10, y);
            y = escribirTexto(contenido, fuente, 10, "Promedio asistencia 30 dias: " + String.format("%.1f", promedioAsistencia) + " dias", MARGEN + 10, y);
            y -= INTERLINEADO;

            y = escribirLineaTabla(contenido, fuenteNegrita, "Nombre", "Correo", "Score", "Ultima Asist.", "Riesgo", MARGEN, y);
            y -= 14;

            for (EntidadMiembro m : miembros) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                String nombreCompleto = persona != null ? persona.getNombreCompleto() : "-";
                String nombre = acortar(nombreCompleto, 25);
                String correo = acortar(persona != null && persona.getCorreo() != null ? persona.getCorreo() : "-", 25);
                String score = m.getScoreRiesgo() != null ? String.valueOf(m.getScoreRiesgo()) : "N/A";
                String ultima = m.getUltimaAsistencia() != null ? m.getUltimaAsistencia().toString() : "-";
                String nivel = obtenerNivelRiesgo(m.getScoreRiesgo());

                y = escribirLineaTabla(contenido, fuente, nombre, correo, score, ultima, nivel, MARGEN, y);
                y -= 14;

                if (y < MARGEN) {
                    contenido.close();
                    pagina = new PDPage();
                    documento.addPage(pagina);
                    contenido = new PDPageContentStream(documento, pagina);
                    y = pagina.getMediaBox().getHeight() - MARGEN;
                }
            }

            contenido.close();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            documento.save(baos);
            documento.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar PDF: " + e.getMessage());
        }
    }

    // ── Reportes para gráficos ──────────────────────────────────────

    public List<Map<String, Object>> obtenerIngresosMensuales() {
        validarReportesAvanzados();
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        Query query = entityManager.createNativeQuery(
            "SELECT TO_CHAR(p.fecha, 'YYYY-MM') AS mes, COALESCE(SUM(p.monto), 0) AS total " +
            "FROM pagos p WHERE p.gimnasio_id = ?1 AND p.estado = 'PAGADO' " +
            "GROUP BY mes ORDER BY mes"
        );
        query.setParameter(1, gimnasioId);
        List<?> resultados = query.getResultList();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Object fila : resultados) {
            Object[] cols = (Object[]) fila;
            Map<String, Object> m = new HashMap<>();
            m.put("mes", cols[0] != null ? cols[0].toString() : "");
            m.put("total", cols[1] instanceof BigDecimal bd ? bd.doubleValue() : ((Number) cols[1]).doubleValue());
            lista.add(m);
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerAsistenciaSemanal() {
        validarReportesAvanzados();
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        Query query = entityManager.createNativeQuery(
            "SELECT TO_CHAR(a.fecha_checkin, 'IYYY-\"W\"IW') AS semana, COUNT(*) AS asistencias " +
            "FROM asistencias a WHERE a.gimnasio_id = ?1 AND a.estado = 'ASISTIO' " +
            "AND a.fecha_checkin >= CURRENT_DATE - INTERVAL '12 weeks' " +
            "GROUP BY semana ORDER BY semana"
        );
        query.setParameter(1, gimnasioId);
        List<?> resultados = query.getResultList();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Object fila : resultados) {
            Object[] cols = (Object[]) fila;
            Map<String, Object> m = new HashMap<>();
            m.put("semana", cols[0] != null ? cols[0].toString() : "");
            m.put("asistencias", ((Number) cols[1]).longValue());
            lista.add(m);
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerRetencionCohorte() {
        validarReportesAvanzados();
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        Query query = entityManager.createNativeQuery(
            "SELECT TO_CHAR(m.fecha_ingreso, 'YYYY-MM') AS cohorte, " +
            "ROUND(100.0 * COUNT(*) FILTER (WHERE m.activo = true) / COUNT(*), 1) AS retention " +
            "FROM miembros m WHERE m.gimnasio_id = ?1 AND m.fecha_ingreso IS NOT NULL " +
            "GROUP BY cohorte ORDER BY cohorte"
        );
        query.setParameter(1, gimnasioId);
        List<?> resultados = query.getResultList();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Object fila : resultados) {
            Object[] cols = (Object[]) fila;
            Map<String, Object> m = new HashMap<>();
            m.put("cohorte", cols[0] != null ? cols[0].toString() : "");
            m.put("retention", cols[1] instanceof BigDecimal bd ? bd.doubleValue() : ((Number) cols[1]).doubleValue());
            lista.add(m);
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerConversionTrial() {
        validarReportesAvanzados();
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        Query query = entityManager.createNativeQuery(
            "WITH trial_starts AS (" +
            "  SELECT DISTINCT mem.miembro_id, MIN(mem.fecha_inicio) AS trial_mes " +
            "  FROM membresias mem JOIN planes p ON p.id = mem.plan_id " +
            "  WHERE p.es_trial = true AND mem.gimnasio_id = ?1 GROUP BY mem.miembro_id" +
            "), converted AS (" +
            "  SELECT DISTINCT ts.miembro_id FROM trial_starts ts " +
            "  JOIN membresias mem ON mem.miembro_id = ts.miembro_id " +
            "  JOIN planes p ON p.id = mem.plan_id " +
            "  WHERE p.es_trial = false AND mem.gimnasio_id = ?1" +
            ") " +
            "SELECT TO_CHAR(ts.trial_mes, 'YYYY-MM') AS mes, " +
            "COUNT(DISTINCT ts.miembro_id) AS trials, " +
            "COUNT(DISTINCT c.miembro_id) AS conversiones " +
            "FROM trial_starts ts LEFT JOIN converted c ON c.miembro_id = ts.miembro_id " +
            "GROUP BY mes ORDER BY mes"
        );
        query.setParameter(1, gimnasioId);
        List<?> resultados = query.getResultList();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Object fila : resultados) {
            Object[] cols = (Object[]) fila;
            Map<String, Object> m = new HashMap<>();
            m.put("mes", cols[0] != null ? cols[0].toString() : "");
            m.put("trials", ((Number) cols[1]).longValue());
            m.put("conversiones", ((Number) cols[2]).longValue());
            lista.add(m);
        }
        return lista;
    }

    private float escribirTexto(PDPageContentStream contenido, PDType1Font fuente, int tamanio, String texto, float x, float y) {
        try {
            contenido.beginText();
            contenido.setFont(fuente, tamanio);
            contenido.newLineAtOffset(x, y);
            contenido.showText(texto);
            contenido.endText();
            return y - INTERLINEADO;
        } catch (Exception e) {
            throw new RuntimeException("Error al escribir texto en PDF", e);
        }
    }

    private float escribirLineaTabla(PDPageContentStream contenido, PDType1Font fuente,
                                      String col1, String col2, String col3, String col4, String col5,
                                      float x, float y) {
        String linea = String.format("%-28s %-28s %-8s %-15s %-10s", col1, col2, col3, col4, col5);
        return escribirTexto(contenido, fuente, 9, linea, x, y);
    }

    private String obtenerNivelRiesgo(Integer score) {
        if (score == null) return "Sin datos";
        if (score < 30) return "Alto";
        if (score < 60) return "Medio";
        return "Bajo";
    }

    private String acortar(String texto, int max) {
        if (texto == null) return "-";
        return texto.length() > max ? texto.substring(0, max - 1) + "." : texto;
    }

    private Map<UUID, EntidadPersona> cargarPersonas(List<EntidadMiembro> miembros) {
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
