# Spec: Scoring de Riesgo + Alertas Email + Reportes PDF

**Fecha:** 2026-06-19
**Iteración:** 2 de 3
**Alcance:** Check-in de asistencia manual, scoring de riesgo de abandono, alertas email vía Resend, reportes PDF exportables

---

## 1. Resumen

Segunda iteración del panel del Dueño. Se agrega registro de asistencia diaria de miembros, un algoritmo de scoring de riesgo de abandono basado en asistencia e inactividad, envío manual de alertas por email usando Resend, y exportación de reportes en PDF.

---

## 2. Stack tecnológico (adicional a iteración 1)

| Capa | Tecnología |
|------|-----------|
| Emails | Resend (resend-java:3.1.0) |
| PDF | iText 8 (com.itextpdf:itext-core:8.0.5) |

---

## 3. Modelo de datos nuevo

### 3.1 Tabla `asistencias`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID | PK |
| gimnasio_id | UUID | FK, aislamiento |
| miembro_id | UUID | FK → miembros |
| fecha | DATE | NOT NULL |
| creado_en | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| UNIQUE | (gimnasio_id, miembro_id, fecha) | No duplicados |

### 3.2 Nuevos campos en `miembros`

| Columna | Tipo | Notas |
|---------|------|-------|
| score_riesgo | INTEGER | Cache, nullable |
| ultima_asistencia | DATE | Cache |
| dias_asistidos_30d | INTEGER | Cache, default 0 |

---

## 4. Algoritmo de scoring

```
dias_desde_ultima = hoy - ultima_asistencia  (si null → 30)
factor_asistencia  = min(40, (dias_asistidos_30d / dias_clase_ultimos_30d) * 40)
factor_inactividad = max(0, 40 - (dias_desde_ultima * 2))
factor_antiguedad  = min(20, meses_activo * 2)

score = factor_asistencia + factor_inactividad + factor_antiguedad
```

Niveles de riesgo:
- **< 30** → Alto (rojo)
- **30-59** → Medio (amarillo)
- **60+** → Bajo (verde)

---

## 5. API Endpoints nuevos

| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/asistencias` | DUENO, ENTRENADOR | Registrar check-in de miembros hoy (batch de IDs) |
| GET | `/api/asistencias/hoy` | DUENO, ENTRENADOR | Listar miembros con check-in registrado hoy |
| POST | `/api/miembros/{id}/recalcular-score` | DUENO, ENTRENADOR | Recalcular score de un miembro |
| POST | `/api/miembros/recalcular-scores` | DUENO | Recalcular scores de todo el gimnasio |
| POST | `/api/notificaciones/enviar-alerta` | DUENO | Enviar email a un miembro vía Resend |
| GET | `/api/reportes/miembros-riesgo/pdf` | DUENO | Descargar PDF de miembros con score de riesgo |
| GET | `/api/reportes/completo/pdf` | DUENO | Descargar PDF completo con estadísticas |

---

## 6. Resend — emails

- SDK: `com.resend:resend-java:3.1.0`
- `ServicioNotificacion` que usa ResendClient
- Template: "Hola {nombre}, notamos que hace {dias} días no venís al box. ¿Todo bien? Tu score actual es {score}. ¡Te esperamos!"
- Config en `application-dev.yml`: `resend.api-key`

---

## 7. PDF — iText 8

- `ServicioReporte` genera PDFs con iText 8
- Formato 1 (solo riesgo): tabla con nombre, correo, score, última asistencia, nivel riesgo
- Formato 2 (completo): tabla + encabezado con stats (total activos, promedio asistencia, miembros en riesgo)
- Color coding: rojo/amarillo/verde para niveles de riesgo

---

## 8. Frontend

### 8.1 PanelControl.tsx — Actualizado con datos reales
- Total miembros activos
- Miembros en riesgo (score < 30)
- Asistencia promedio 30d

### 8.2 PaginaAsistencias.tsx — Nueva
- Lista con checkboxes de todos los miembros activos
- POST batch a `/api/asistencias`
- Miembros ya registrados hoy aparecen marcados (gris)

### 8.3 PaginaMiembros.tsx — Columna de riesgo
- Chip rojo/amarillo/verde con score
- Botón de alerta (campana) que abre form para enviar email

### 8.4 PaginaReportes.tsx — Nueva
- Card "Miembros en riesgo" → descargar PDF
- Card "Reporte completo" → descargar PDF

### 8.5 BarraLateral — Actualizada
- Link "Asistencias" para DUENO y ENTRENADOR
- Link "Reportes" solo para DUENO

---

## 9. Migraciones

```
V6__crear_tabla_asistencias.sql
V7__agregar_campos_score_miembros.sql
```

---

## 10. Fuera de alcance
- Encuestas post-entreno (iteración futura)
- Alertas automáticas por umbral (solo manuales en esta iteración)
- QR code para check-in
