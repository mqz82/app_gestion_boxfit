import clienteAxios from "./clienteAxios"
import type { Miembro } from "@/tipos"

export const listarMiembros = async (busqueda?: string): Promise<Miembro[]> => {
  const respuesta = await clienteAxios.get<Miembro[]>("/miembros", { params: { busqueda } })
  return respuesta.data
}

export const obtenerMiembro = async (id: string): Promise<Miembro> => {
  const respuesta = await clienteAxios.get<Miembro>(`/miembros/${id}`)
  return respuesta.data
}

export const crearMiembro = async (datos: Omit<Miembro, "id" | "activo"> & { contrasena?: string }): Promise<Miembro> => {
  const respuesta = await clienteAxios.post<Miembro>("/miembros", datos)
  return respuesta.data
}

export const actualizarMiembro = async (id: string, datos: Omit<Miembro, "id" | "activo">): Promise<Miembro> => {
  const respuesta = await clienteAxios.put<Miembro>(`/miembros/${id}`, datos)
  return respuesta.data
}

export const desactivarMiembro = async (id: string): Promise<void> => {
  await clienteAxios.delete(`/miembros/${id}`)
}

export interface DashboardMiembro {
  nombre: string
  rachaActual: number
  score: number | null
  nivel: number
  badges: number
}

export const obtenerDashboard = async (): Promise<DashboardMiembro> => {
  const respuesta = await clienteAxios.get<DashboardMiembro>("/miembros/me/dashboard")
  return respuesta.data
}

export const obtenerPerfil = async (): Promise<Miembro> => {
  const respuesta = await clienteAxios.get<Miembro>("/miembros/me/perfil")
  return respuesta.data
}
