# Spec: App del Socio — Dashboard, Rutina del Día, Logros, Encuestas

**Fecha:** 2026-06-19
**Iteración:** 3 de 4
**Alcance:** Vista del Miembro con dashboard, WOD diario, sistema de logros/badges/niveles, encuestas post-entreno + gestión de encuestas por el Dueño

---

## 1. Resumen

Tercera iteración. El Miembro (socio del box) accede con sus credenciales y ve su dashboard personal, la rutina del día con video, sus logros/badges/niveles, y responde encuestas. El Dueño gestiona encuestas y badges manuales. Los badges automáticos se ganan por hitos de asistencia.

---

## 2. Convenciones

Todo en español. Mismo proyecto `boxfit-web/`, rutas por rol. Sin comentarios. Package base `com.boxfit.api`.

---

## 3. Modelo de datos nuevo

### 3.1 Tabla `encuestas`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID PK | |
| gimnasio_id | UUID | Aislamiento |
| titulo | VARCHAR(200) | |
| preguntas | JSONB | `[{texto, tipo("1-5"\|"abierta")}]` |
| activa | BOOLEAN | DEFAULT true |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 3.2 Tabla `encuestas_miembros`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID PK | |
| encuesta_id | UUID FK → encuestas | |
| miembro_id | UUID FK → miembros | |
| enviada_en | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| respondida | BOOLEAN | DEFAULT false |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 3.3 Tabla `encuestas_respuestas`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID PK | |
| encuesta_id | UUID FK → encuestas | |
| miembro_id | UUID FK → miembros | |
| respuestas | JSONB | `[{pregunta_idx, valor}]` |
| respondida_en | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 3.4 Tabla `logros`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID PK | |
| gimnasio_id | UUID | NULL = global |
| nombre | VARCHAR(100) | |
| descripcion | VARCHAR(255) | |
| icono | VARCHAR(50) | Emoji o nombre icono |
| tipo | VARCHAR(15) | AUTOMATICO o MANUAL |
| condicion | JSONB | `{tipo:"asistencias_total", valor:50}` |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 3.5 Tabla `logros_miembros`

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID PK | |
| miembro_id | UUID FK → miembros | |
| logro_id | UUID FK → logros | |
| obtenido_en | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 3.6 Nuevos campos en `miembros`

| Columna | Tipo | Notas |
|---------|------|-------|
| racha_actual | INTEGER | DEFAULT 0 |
| nivel | INTEGER | DEFAULT 1 |

---

## 4. Creación de cuenta de miembro

Al crear un miembro, `ServicioMiembro.crearMiembro()`:
1. Genera contraseña aleatoria (8 caracteres alfanuméricos)
2. Crea `EntidadUsuario` con `rol=MIEMBRO`, `gimnasio_id`, `correo`, hash BCrypt
3. Asigna `usuario_id` en `EntidadMiembro`
4. La respuesta incluye el campo `contrasenaGenerada` visible solo en creación

La contraseña se puede configurar como genérica desde `application-dev.yml` (`miembro.contrasena-por-defecto`).

---

## 5. API Endpoints

### 5.1 Miembro (rol MIEMBRO)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/miembros/me/perfil` | Datos del miembro autenticado |
| GET | `/api/miembros/me/dashboard` | Dashboard: próxima rutina, racha, score, nivel, encuestas pendientes |
| GET | `/api/rutinas/del-dia` | WOD del día del gimnasio |
| GET | `/api/logros/mis-logros` | Badges obtenidos por el miembro |
| POST | `/api/encuestas/{id}/responder` | Responder encuesta pendiente |

### 5.2 Dueño (rol DUENO)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/encuestas` | Crear encuesta |
| GET | `/api/encuestas` | Listar encuestas del gimnasio |
| GET | `/api/encuestas/{id}` | Ver encuesta con preguntas |
| POST | `/api/encuestas/{id}/enviar` | Enviar encuesta a miembros (batch de IDs) |
| GET | `/api/encuestas/{id}/resultados` | Ver respuestas agregadas |
| POST | `/api/logros` | Crear logro |
| GET | `/api/logros` | Listar logros (globales + del gimnasio) |
| POST | `/api/logros/{id}/otorgar` | Asignar logro manual a miembro |

---

## 6. Logros automáticos

Al registrar asistencia, se verifican y otorgan automáticamente:

| Logro | Condición | Icono |
|-------|-----------|-------|
| Primer día | 1 asistencia | 🏋️ |
| Racha 7 | 7 días consecutivos | 🔥 |
| Racha 30 | 30 días consecutivos | 💪 |
| 50 clases | 50 asistencias totales | ⭐ |
| 100 clases | 100 asistencias totales | 🌟 |

Cada 3 badges = +1 nivel automático (campo `nivel` en miembros).

---

## 7. Flujo de encuestas

1. Dueño crea encuesta (título + preguntas dinámicas tipo 1-5 o texto libre)
2. Dueño la envía a miembros seleccionados (batch POST IDs)
3. Miembro ve encuestas pendientes en su dashboard
4. Miembro responde → guardado en `encuestas_respuestas`, `encuestas_miembros.respondida = true`
5. Dueño ve resultados agregados en `/api/encuestas/{id}/resultados`

---

## 8. Frontend

### 8.1 Páginas del Miembro

- `PaginaDashboardMiembro` — racha actual, score, nivel, próxima rutina, encuestas pendientes
- `PaginaRutinaDelDia` — WOD completo con video embed YouTube
- `PaginaMisLogros` — grilla de badges + barra progreso nivel
- `PaginaMisEncuestas` — encuestas pendientes + formulario de respuesta

### 8.2 Páginas del Dueño (nuevas)

- `PaginaEncuestas` — CRUD encuestas, enviar a miembros, ver resultados

### 8.3 Cambios en layout

- `BarraLateral`: agrega links para MIEMBRO (Dashboard, Rutina día, Mis logros, Encuestas)
- `App.tsx`: nuevas rutas protegidas por rol MIEMBRO

---

## 9. Seguridad

- El miembro solo ve sus datos (`/me/*`)
- `FiltroGimnasio` asegura aislamiento por gimnasio_id
- Login para MIEMBRO igual que DUENO — mismo endpoint `/api/autenticacion/login`

---

## 10. Migraciones

```
V8__crear_tabla_encuestas.sql
V9__crear_tabla_encuestas_miembros.sql
V10__crear_tabla_encuestas_respuestas.sql
V11__crear_tabla_logros.sql
V12__crear_tabla_logros_miembros.sql
V13__agregar_campos_miembro.sql
V14__insertar_logros_por_defecto.sql
```

---

## 11. Fuera de alcance  

- Galería de fotos antes/después
- Registro público de miembros
- QR code para check-in
- Landing page / Stripe
