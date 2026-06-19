import clienteAxios from "./clienteAxios"
import type { Rutina } from "@/tipos"

export const listarRutinas = async (): Promise<Rutina[]> => {
  const respuesta = await clienteAxios.get<Rutina[]>("/rutinas")
  return respuesta.data
}

export const obtenerRutina = async (id: string): Promise<Rutina> => {
  const respuesta = await clienteAxios.get<Rutina>(`/rutinas/${id}`)
  return respuesta.data
}

export const crearRutina = async (datos: {
  nombre: string
  descripcion: string
  tipoWod: string
  ejercicios: { nombre: string; repeticiones: number; peso: number; notas: string }[]
  urlVideo: string
  fechaProgramada: string
  entrenadorId: string
}): Promise<Rutina> => {
  const respuesta = await clienteAxios.post<Rutina>("/rutinas", datos)
  return respuesta.data
}

export const actualizarRutina = async (id: string, datos: {
  nombre: string
  descripcion: string
  tipoWod: string
  ejercicios: { nombre: string; repeticiones: number; peso: number; notas: string }[]
  urlVideo: string
  fechaProgramada: string
  entrenadorId: string
}): Promise<Rutina> => {
  const respuesta = await clienteAxios.put<Rutina>(`/rutinas/${id}`, datos)
  return respuesta.data
}

export const eliminarRutina = async (id: string): Promise<void> => {
  await clienteAxios.delete(`/rutinas/${id}`)
}

export const obtenerRutinaDelDia = async (): Promise<Rutina | null> => {
  const respuesta = await clienteAxios.get<Rutina>("/rutinas/del-dia")
  return respuesta.data
}
