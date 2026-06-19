# Spec: Panel SuperAdmin — Gestión Global de Gimnasios

**Fecha:** 2026-06-19 | **Iteración:** 4 de 4
**Alcance:** CRUD de gimnasios, dashboard global, suplantación de Dueño por gimnasio

## 1. Resumen
El SuperAdmin no tiene gimnasio propio. Selecciona un gimnasio y ve el mismo panel del Dueño para ese box. Además tiene un dashboard global con métricas de todos los gimnasios.

## 2. Modelo
**Tabla `gimnasios`:** id UUID PK, nombre, email_contacto, telefono, activo boolean, plan VARCHAR(20) DEFAULT 'FREE', creado_en, actualizado_en

## 3. Endpoints
- GET/POST `/api/gimnasios`, PUT `/api/gimnasios/{id}` (SUPER_ADMIN)
- POST `/api/gimnasios/{id}/seleccionar` → nuevo JWT con gimnasioId
- GET `/api/superadmin/dashboard` → stats globales

## 4. Seguridad
- SuperAdmin con gimnasio_id=NULL puede ver/operar sobre todos los gyms
- Al seleccionar gym → JWT incluye gimnasioId → actúa como Dueño
- FiltroGimnasio permite NULL para SUPER_ADMIN

## 5. Frontend
- PaginaDashboardSuperAdmin + PaginaGimnasios + Selector gimnasio en header
- Sidebar SUPER_ADMIN = sidebar DUENO + link "Gimnasios"

## 6. Migraciones
- V15__crear_tabla_gimnasios.sql
- V16__insertar_gimnasio_y_superadmin.sql
