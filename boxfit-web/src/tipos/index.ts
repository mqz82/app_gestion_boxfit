export interface Usuario {
  id: string
  correo: string
  rol: "SUPER_ADMIN" | "DUENO" | "ENTRENADOR" | "MIEMBRO"
  nombre: string
}

export interface Miembro {
  id: string
  nombre: string
  apellido: string
  correo: string
  telefono: string
  fechaIngreso: string
  fechaNacimiento: string
  activo: boolean
  rachaActual?: number
  nivel?: number
  contrasenaGenerada?: string
  fechaExpiracionMembresia?: string
  planMembresia?: string
}

export interface Rutina {
  id: string
  nombre: string
  descripcion: string
  tipoWod: string
  ejercicios: Ejercicio[]
  urlVideo: string
  fechaProgramada: string
  entrenadorId: string
}

export interface Ejercicio {
  nombre: string
  repeticiones: number
  peso: number
  notas: string
}

export interface Entrenador {
  id: string
  nombre: string
  apellido: string
  correo: string
  activo: boolean
}

export interface RespuestaLogin {
  token: string
  rol: string
  nombre: string
}

export interface ErrorApi {
  codigo: string
  mensaje: string
  detalles: string[] | null
}

export interface DatosPanel {
  totalMiembros: number
  miembrosEnRiesgo: number
  promedioAsistencia: number
}
