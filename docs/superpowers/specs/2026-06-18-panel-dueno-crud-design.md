# Spec: Panel del Dueño — CRUD de Miembros, Rutinas y Entrenadores

**Fecha:** 2026-06-18
**Iteración:** 1 de 3
**Alcance:** Login del Dueño + CRUD multi-tenant de miembros, rutinas y entrenadores

---

## 1. Resumen

Plataforma SaaS multi-gimnasio. Primera iteración: un Dueño de box inicia sesión y gestiona sus miembros, rutinas diarias (WODs) y entrenadores. Cada gimnasio ve solo sus datos (`gimnasio_id`).

---

## 2. Stack tecnológico

| Capa | Tecnología |
|------|-----------|
| Backend | Spring Boot 3 + Java 17 + Maven |
| Base de datos | PostgreSQL 16 + Flyway |
| Frontend | React 18 + Vite 6 + TypeScript + Tailwind CSS 4 |
| Componentes UI | ShadCN UI (New York style) |
| HTTP Client | Axios |
| Routing | React Router 7 |
| Formularios | React Hook Form + Zod |
| Notificaciones | Sonner |
| Iconos | Lucide React |
| Testing Backend | JUnit 5 + Mockito + Testcontainers |
| Testing Frontend | Vitest + Testing Library |

---

## 3. Convención de nomenclatura

**Todo en español** — clases, métodos, variables, tablas, columnas, endpoints, rutas frontend, carpetas, componentes, funciones. Sin comentarios en el código.

---

## 4. Estructura de proyectos

Dos proyectos independientes:

```
C:\Proyectos\Mqz\app_gestion_boxfit\
├── boxfit-api/          # Spring Boot 3
└── boxfit-web/          # React 18 + Vite
```

---

## 5. Backend: `boxfit-api/`

### 5.1 Paquetes

```
src/main/java/com/boxfit/api/
├── BoxfitApiApplication.java
├── configuracion/
│   ├── ConfiguracionSeguridad.java
│   ├── ConfiguracionWeb.java
│   └── ConfiguracionGimnasio.java
├── seguridad/
│   ├── ProveedorJwt.java
│   ├── FiltroAutenticacionJwt.java
│   ├── UsuarioPrincipal.java
│   └── Rol.java                         # SUPER_ADMIN, DUENO, ENTRENADOR, MIEMBRO
├── gimnasio/
│   ├── ContextoGimnasio.java            # ThreadLocal<UUID>
│   ├── FiltroGimnasio.java
│   └── ConscienteDeGimnasio.java
├── autenticacion/
│   ├── ControladorAutenticacion.java
│   ├── ServicioAutenticacion.java
│   └── dto/
├── usuario/
│   ├── EntidadUsuario.java
│   └── RepositorioUsuario.java
├── miembro/
│   ├── ControladorMiembro.java
│   ├── ServicioMiembro.java
│   ├── RepositorioMiembro.java
│   ├── EntidadMiembro.java
│   └── dto/
├── rutina/
│   ├── ControladorRutina.java
│   ├── ServicioRutina.java
│   ├── RepositorioRutina.java
│   ├── EntidadRutina.java
│   └── dto/
├── entrenador/
│   ├── ControladorEntrenador.java
│   ├── ServicioEntrenador.java
│   ├── RepositorioEntrenador.java
│   ├── EntidadEntrenador.java
│   └── dto/
└── comun/
    ├── EntidadBase.java                 # id, creadoEn, actualizadoEn
    ├── ErrorApi.java
    └── ManejadorGlobalExcepciones.java
```

### 5.2 Modelo de datos

**Tabla `usuarios`**

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID | PK |
| gimnasio_id | UUID | FK, aislamiento multi-tenant |
| correo | VARCHAR(255) | Único |
| contrasena_hash | VARCHAR(255) | BCrypt |
| rol | VARCHAR(20) | SUPER_ADMIN, DUENO, ENTRENADOR, MIEMBRO |
| activo | BOOLEAN | DEFAULT true |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

**Tabla `miembros`**

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID | PK |
| gimnasio_id | UUID | FK, aislamiento |
| usuario_id | UUID | FK → usuarios, nullable |
| nombre | VARCHAR(100) | |
| apellido | VARCHAR(100) | |
| correo | VARCHAR(255) | |
| telefono | VARCHAR(20) | |
| fecha_ingreso | DATE | |
| fecha_nacimiento | DATE | |
| activo | BOOLEAN | DEFAULT true |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

**Tabla `rutinas`**

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID | PK |
| gimnasio_id | UUID | FK, aislamiento |
| nombre | VARCHAR(200) | |
| descripcion | TEXT | |
| tipo_wod | VARCHAR(20) | AMRAP, EMOM, FOR_TIME, etc. |
| ejercicios | JSONB | [{nombre, repeticiones, peso, notas}] |
| url_video | VARCHAR(500) | |
| fecha_programada | DATE | |
| entrenador_id | UUID | FK → entrenadores |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

**Tabla `entrenadores`**

| Columna | Tipo | Notas |
|---------|------|-------|
| id | UUID | PK |
| gimnasio_id | UUID | FK, aislamiento |
| usuario_id | UUID | FK → usuarios |
| nombre | VARCHAR(100) | |
| apellido | VARCHAR(100) | |
| correo | VARCHAR(255) | |
| activo | BOOLEAN | DEFAULT true |
| creado_en | TIMESTAMP | |
| actualizado_en | TIMESTAMP | |

### 5.3 API Endpoints

| Método | Ruta | Rol | Código |
|--------|------|-----|--------|
| POST | `/api/autenticacion/login` | Público | 200 → `{token, rol, nombre}` |
| GET | `/api/miembros` | DUENO, ENTRENADOR | 200 → `[{...}]` |
| POST | `/api/miembros` | DUENO | 201 → `{...}` |
| PUT | `/api/miembros/{id}` | DUENO | 200 → `{...}` |
| DELETE | `/api/miembros/{id}` | DUENO | 204 |
| GET | `/api/rutinas` | DUENO, ENTRENADOR | 200 → `[{...}]` |
| POST | `/api/rutinas` | DUENO, ENTRENADOR | 201 → `{...}` |
| PUT | `/api/rutinas/{id}` | DUENO, ENTRENADOR | 200 → `{...}` |
| DELETE | `/api/rutinas/{id}` | DUENO | 204 |
| GET | `/api/entrenadores` | DUENO | 200 → `[{...}]` |
| POST | `/api/entrenadores` | DUENO | 201 → `{...}` |
| PUT | `/api/entrenadores/{id}` | DUENO | 200 → `{...}` |
| DELETE | `/api/entrenadores/{id}` | DUENO | 204 |

### 5.4 Seguridad

- JWT HS256, expiración 24h
- Payload JWT: `{ sub: usuarioId, rol: "DUENO", gimnasioId: uuid }`
- `FiltroAutenticacionJwt` → extrae JWT del header, valida, setea SecurityContext
- `FiltroGimnasio` → extrae `gimnasioId` del JWT, lo guarda en `ContextoGimnasio`
- Todos los repositorios consultan filtrando por `gimnasio_id` del contexto
- RBAC: `DUENO` gestiona todo su gimnasio, `ENTRENADOR` puede crear/editar rutinas

### 5.5 Manejo de errores

Formato de respuesta de error:
```json
{
  "codigo": "MIEMBRO_NO_ENCONTRADO",
  "mensaje": "El miembro con id X no existe o no pertenece a tu gimnasio",
  "detalles": null
}
```

- 400 → validación de datos
- 401 → token inválido/expirado
- 403 → rol sin permisos
- 404 → recurso no encontrado
- 500 → error interno

---

## 6. Frontend: `boxfit-web/`

### 6.1 Estructura

```
src/
├── main.tsx
├── App.tsx
├── index.css
├── api/
│   ├── clienteAxios.ts
│   ├── apiAutenticacion.ts
│   ├── apiMiembros.ts
│   ├── apiRutinas.ts
│   └── apiEntrenadores.ts
├── contexto/
│   └── ContextoAutenticacion.tsx
├── componentes/
│   ├── ui/                              # ShadCN (button, input, dialog, table, etc.)
│   ├── diseno/
│   │   ├── BarraLateral.tsx
│   │   ├── Encabezado.tsx
│   │   └── ContenedorPrincipal.tsx
│   ├── TablaDatos.tsx
│   ├── FormularioMiembro.tsx
│   ├── FormularioRutina.tsx
│   ├── FormularioEntrenador.tsx
│   └── DialogoConfirmacion.tsx
├── paginas/
│   ├── PaginaLogin.tsx
│   ├── PanelControl.tsx
│   ├── PaginaMiembros.tsx
│   ├── PaginaRutinas.tsx
│   ├── PaginaEntrenadores.tsx
│   └── PaginaNoEncontrada.tsx
├── tipos/
│   └── index.ts
└── utilidades/
    └── formateadores.ts
```

### 6.2 Flujo de autenticación

1. Usuario accede a `/login` → `PaginaLogin`
2. POST `/api/autenticacion/login` con `{ correo, contrasena }`
3. Respuesta: `{ token, rol, nombre }`
4. Token se guarda en `localStorage`, contexto actualiza estado
5. Redirect a `/miembros`
6. `clienteAxios` intercepta requests y agrega `Authorization: Bearer <token>`
7. Interceptor de respuesta 401 → limpia token, redirect a `/login`

### 6.3 Navegación y layout

- `ContenedorPrincipal` — layout con sidebar izquierda + área de contenido
- `BarraLateral` — links según rol:
  - DUENO: Panel, Miembros, Rutinas, Entrenadores
  - ENTRENADOR: Panel, Miembros (solo lectura), Rutinas
- `Encabezado` — nombre del usuario logueado + botón cerrar sesión

### 6.4 Páginas

**`PaginaMiembros`**
- Tabla: nombre, apellido, correo, teléfono, fecha ingreso, activo (chip verde/rojo)
- Botón "Nuevo miembro" → Dialog con `FormularioMiembro`
- Cada fila: botón editar (mismo formulario en modo edición) y botón desactivar con `DialogoConfirmacion`
- Barra de búsqueda por texto (nombre/apellido)

**`PaginaRutinas`**
- Tabla: nombre, tipo WOD, entrenador asignado, fecha programada
- Botón "Nueva rutina" → Dialog con `FormularioRutina`
- `FormularioRutina`: nombre, descripción, tipo WOD (select), fecha, entrenador (select desde API), lista dinámica de ejercicios (agregar/quitar filas con nombre, reps, peso, notas), url video
- Cada fila: editar / eliminar con confirmación

**`PaginaEntrenadores`**
- Tabla: nombre, apellido, correo, activo
- Botón "Nuevo entrenador" → Dialog con `FormularioEntrenador`
- `FormularioEntrenador`: nombre, apellido, correo, contraseña inicial
- Cada fila: editar / desactivar con confirmación

### 6.5 Componentes compartidos

**`TablaDatos`** — tabla genérica con:
- Props: `columnas`, `datos`, `estaCargando`, `alBuscar`
- Búsqueda por texto
- Paginación
- Manejo de estado vacío ("No se encontraron resultados")

**`DialogoConfirmacion`** — modal con:
- Props: `abierto`, `titulo`, `mensaje`, `alConfirmar`, `alCancelar`
- Estilo destructivo para eliminar/desactivar

### 6.6 Tipos TypeScript

```typescript
interface Usuario {
  id: string;
  correo: string;
  rol: "SUPER_ADMIN" | "DUENO" | "ENTRENADOR" | "MIEMBRO";
  nombre: string;
}

interface Miembro {
  id: string;
  nombre: string;
  apellido: string;
  correo: string;
  telefono: string;
  fechaIngreso: string;
  fechaNacimiento: string;
  activo: boolean;
}

interface Rutina {
  id: string;
  nombre: string;
  descripcion: string;
  tipoWod: string;
  ejercicios: Ejercicio[];
  urlVideo: string;
  fechaProgramada: string;
  entrenadorId: string;
  entrenadorNombre: string;
}

interface Ejercicio {
  nombre: string;
  repeticiones: number;
  peso: number;
  notas: string;
}

interface Entrenador {
  id: string;
  nombre: string;
  apellido: string;
  correo: string;
  activo: boolean;
}
```

---

## 7. Testing

| Capa | Herramienta | Alcance |
|------|-------------|---------|
| Backend unitarios | JUnit 5 + Mockito | Servicios, controladores |
| Backend integración | SpringBootTest + Testcontainers | Repositorios + endpoints |
| Frontend unitarios | Vitest + Testing Library | Componentes, hooks, formularios |

---

## 8. Aislamiento multi-gimnasio

- Cada request incluye `gimnasio_id` en el JWT
- `FiltroGimnasio` lo extrae y lo guarda en `ContextoGimnasio` (ThreadLocal)
- Repositorios usan `findByGimnasioId()` en todas las queries
- Un Dueño del gimnasio A no puede ver/modificar datos del gimnasio B
- El seed inicial crea un usuario Dueño de prueba con su gimnasio asignado

---

## 9. Fuera de alcance (iteraciones futuras)

- Landing page con planes de precio
- Panel SuperAdmin (MRR, churn, gimnasios activos)
- App del miembro (dashboard, racha, galería, gamificación)
- Scoring de riesgo de abandono
- Alertas automáticas por email (Resend)
- Reportes PDF exportables
- Stripe Connect / facturación recurrente
- Registro de gimnasios nuevos

---

## 10. Configuración de desarrollo

**Backend** — `application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/boxfit
    username: boxfit
    password: boxfit_dev
  jpa:
    hibernate:
      ddl-auto: validate
jwt:
  secreto: c2VjcmV0b3BhcmFqd3RkZWJveGZpdGFwaTIwMjY=
  expiracion: 86400000
```

**Frontend** — `.env`:
```
VITE_API_URL=http://localhost:8080/api
```
