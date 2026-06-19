# Spec: Membresías + Horarios

**Fecha:** 2026-06-19 | **Iteración:** 5 de 5
**Alcance:** Membresías con bloqueo de check-in, CRUD de horarios semanales

## 1. Membresías
- Nuevos campos en miembros: fecha_expiracion_membresia (DATE), plan_membresia (VARCHAR)
- Check-in bloqueado si membresía vencida
- Dueño gestiona fechas y planes manualmente

## 2. Horarios
- Tabla horarios: dia_semana (LUNES-SABADO), hora (TIME), nombre_clase
- CRUD completo para Dueño
- Vista semanal para Miembros y público
- Seed desde archivo horario_box.md (36 registros)
