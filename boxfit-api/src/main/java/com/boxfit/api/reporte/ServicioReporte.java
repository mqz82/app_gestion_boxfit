package com.boxfit.api.reporte;

import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioReporte {

    private final RepositorioMiembro repositorioMiembro;
    private static final float MARGEN = 50;
    private static final float INTERLINEADO = 18;

    public ServicioReporte(RepositorioMiembro repositorioMiembro) {
        this.repositorioMiembro = repositorioMiembro;
    }

    public byte[] generarReporteMiembrosRiesgo() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);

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
                String nombre = acortar(m.getNombre() + " " + m.getApellido(), 25);
                String correo = acortar(m.getCorreo() != null ? m.getCorreo() : "-", 25);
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
            double promedioAsistencia = miembros.stream().mapToInt(m -> m.getDiasAsistidos30d() != null ? m.getDiasAsistidos30d() : 0).average().orElse(0);

            y = escribirTexto(contenido, fuenteNegrita, 11, "Resumen:", MARGEN, y);
            y = escribirTexto(contenido, fuente, 10, "Total miembros activos: " + miembros.size(), MARGEN + 10, y);
            y = escribirTexto(contenido, fuente, 10, "Miembros en riesgo (score < 30): " + enRiesgo, MARGEN + 10, y);
            y = escribirTexto(contenido, fuente, 10, "Promedio asistencia 30 dias: " + String.format("%.1f", promedioAsistencia) + " dias", MARGEN + 10, y);
            y -= INTERLINEADO;

            y = escribirLineaTabla(contenido, fuenteNegrita, "Nombre", "Correo", "Score", "Ultima Asist.", "Riesgo", MARGEN, y);
            y -= 14;

            for (EntidadMiembro m : miembros) {
                String nombre = acortar(m.getNombre() + " " + m.getApellido(), 25);
                String correo = acortar(m.getCorreo() != null ? m.getCorreo() : "-", 25);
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
}
