import clienteAxios from "./clienteAxios"

export interface Gimnasio {
  id: string
  nombre: string
  emailContacto: string
  telefono: string
  activo: boolean
  plan: string
}

export const listarGimnasios = async (): Promise<Gimnasio[]> => {
  const respuesta = await clienteAxios.get<Gimnasio[]>("/gimnasios")
  return respuesta.data
}

export const crearGimnasio = async (datos: { nombre: string; emailContacto?: string; telefono?: string; plan?: string }): Promise<Gimnasio> => {
  const respuesta = await clienteAxios.post<Gimnasio>("/gimnasios", datos)
  return respuesta.data
}

export const actualizarGimnasio = async (id: string, datos: { nombre: string; emailContacto?: string; telefono?: string; plan?: string }): Promise<Gimnasio> => {
  const respuesta = await clienteAxios.put<Gimnasio>(`/gimnasios/${id}`, datos)
  return respuesta.data
}

export const seleccionarGimnasio = async (id: string): Promise<{ token: string }> => {
  const respuesta = await clienteAxios.post<{ token: string }>(`/gimnasios/${id}/seleccionar`)
  return respuesta.data
}
