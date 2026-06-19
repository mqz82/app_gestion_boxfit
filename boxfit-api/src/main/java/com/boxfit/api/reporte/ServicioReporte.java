package com.boxfit.api.reporte;

import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioReporte {

    private final RepositorioMiembro repositorioMiembro;

    public ServicioReporte(RepositorioMiembro repositorioMiembro) {
        this.repositorioMiembro = repositorioMiembro;
    }

    public byte[] generarReporteMiembrosRiesgo() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document documento = new Document(pdf);

        documento.add(new Paragraph("BoxFit - Reporte de Miembros en Riesgo")
                .setFontSize(16).setBold().setTextAlignment(TextAlignment.CENTER));
        documento.add(new Paragraph("Fecha: " + LocalDate.now()).setFontSize(10));
        documento.add(new Paragraph("\n"));

        Table tabla = new Table(UnitValue.createPercentArray(new float[]{3, 3, 1, 2, 2}));
        tabla.setWidth(UnitValue.createPercentValue(100));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Nombre").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Correo").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Score").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Última Asist.").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Riesgo").setBold()));

        for (EntidadMiembro m : miembros) {
            tabla.addCell(new Cell().add(new Paragraph(m.getNombre() + " " + m.getApellido())));
            tabla.addCell(new Cell().add(new Paragraph(m.getCorreo() != null ? m.getCorreo() : "-")));
            tabla.addCell(new Cell().add(new Paragraph(String.valueOf(m.getScoreRiesgo() != null ? m.getScoreRiesgo() : "N/A"))));
            tabla.addCell(new Cell().add(new Paragraph(m.getUltimaAsistencia() != null ? m.getUltimaAsistencia().toString() : "-")));
            String nivel = obtenerNivelRiesgo(m.getScoreRiesgo());
            tabla.addCell(new Cell().add(new Paragraph(nivel)));
        }

        documento.add(tabla);
        documento.close();
        return baos.toByteArray();
    }

    public byte[] generarReporteCompleto() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document documento = new Document(pdf);

        documento.add(new Paragraph("BoxFit - Reporte Completo del Gimnasio")
                .setFontSize(16).setBold().setTextAlignment(TextAlignment.CENTER));
        documento.add(new Paragraph("Fecha: " + LocalDate.now()).setFontSize(10));

        long enRiesgo = miembros.stream().filter(m -> m.getScoreRiesgo() != null && m.getScoreRiesgo() < 30).count();
        double promedioAsistencia = miembros.stream().mapToInt(EntidadMiembro::getDiasAsistidos30d).average().orElse(0);

        documento.add(new Paragraph("\nResumen:"));
        documento.add(new Paragraph("Total miembros activos: " + miembros.size()));
        documento.add(new Paragraph("Miembros en riesgo (score < 30): " + enRiesgo));
        documento.add(new Paragraph("Promedio asistencia 30 días: " + String.format("%.1f", promedioAsistencia) + " días"));
        documento.add(new Paragraph("\n"));

        Table tabla = new Table(UnitValue.createPercentArray(new float[]{3, 3, 1, 2, 2}));
        tabla.setWidth(UnitValue.createPercentValue(100));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Nombre").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Correo").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Score").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Última Asist.").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Riesgo").setBold()));

        for (EntidadMiembro m : miembros) {
            tabla.addCell(new Cell().add(new Paragraph(m.getNombre() + " " + m.getApellido())));
            tabla.addCell(new Cell().add(new Paragraph(m.getCorreo() != null ? m.getCorreo() : "-")));
            tabla.addCell(new Cell().add(new Paragraph(String.valueOf(m.getScoreRiesgo() != null ? m.getScoreRiesgo() : "N/A"))));
            tabla.addCell(new Cell().add(new Paragraph(m.getUltimaAsistencia() != null ? m.getUltimaAsistencia().toString() : "-")));
            tabla.addCell(new Cell().add(new Paragraph(obtenerNivelRiesgo(m.getScoreRiesgo()))));
        }

        documento.add(tabla);
        documento.close();
        return baos.toByteArray();
    }

    private String obtenerNivelRiesgo(Integer score) {
        if (score == null) return "Sin datos";
        if (score < 30) return "Alto";
        if (score < 60) return "Medio";
        return "Bajo";
    }
}
