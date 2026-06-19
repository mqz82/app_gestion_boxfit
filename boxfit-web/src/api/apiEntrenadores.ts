import clienteAxios from "./clienteAxios"
import type { Entrenador } from "@/tipos"

export const listarEntrenadores = async (): Promise<Entrenador[]> => {
  const respuesta = await clienteAxios.get<Entrenador[]>("/entrenadores")
  return respuesta.data
}

export const obtenerEntrenador = async (id: string): Promise<Entrenador> => {
  const respuesta = await clienteAxios.get<Entrenador>(`/entrenadores/${id}`)
  return respuesta.data
}

export const crearEntrenador = async (datos: {
  nombre: string
  apellido: string
  correo: string
  contrasena: string
}): Promise<Entrenador> => {
  const respuesta = await clienteAxios.post<Entrenador>("/entrenadores", datos)
  return respuesta.data
}

export const actualizarEntrenador = async (id: string, datos: {
  nombre: string
  apellido: string
  correo: string
}): Promise<Entrenador> => {
  const respuesta = await clienteAxios.put<Entrenador>(`/entrenadores/${id}`, datos)
  return respuesta.data
}

export const desactivarEntrenador = async (id: string): Promise<void> => {
  await clienteAxios.delete(`/entrenadores/${id}`)
}
