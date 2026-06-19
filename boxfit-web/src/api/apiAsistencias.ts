import clienteAxios from "./clienteAxios"

export interface RespuestaAsistenciaHoy {
  miembroId: string
  nombre: string
  apellido: string
}

export const listarAsistenciaHoy = async (): Promise<RespuestaAsistenciaHoy[]> => {
  const respuesta = await clienteAxios.get<RespuestaAsistenciaHoy[]>("/asistencias/hoy")
  return respuesta.data
}

export const registrarAsistencia = async (miembrosIds: string[]): Promise<void> => {
  await clienteAxios.post("/asistencias", { miembrosIds })
}
