import clienteAxios from "./clienteAxios"
import type { Entrenador } from "@/tipos"

export const listarEntrenadores = async (): Promise<Entrenador[]> => {
  const respuesta = await clienteAxios.get<Entrenador[]>("/entrenadores")
  return respuesta.data
}
