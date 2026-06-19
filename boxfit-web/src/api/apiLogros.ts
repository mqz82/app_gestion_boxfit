import clienteAxios from "./clienteAxios"

export interface Logro {
  id: string
  nombre: string
  descripcion: string
  icono: string
  tipo: string
  obtenido: boolean
}

export const listarMisLogros = async (): Promise<Logro[]> => {
  const respuesta = await clienteAxios.get<Logro[]>("/logros/mis-logros")
  return respuesta.data
}

export const listarLogros = async (): Promise<Logro[]> => {
  const respuesta = await clienteAxios.get<Logro[]>("/logros")
  return respuesta.data
}

export const crearLogro = async (datos: { nombre: string; descripcion: string; icono: string; tipo: string; condicion?: Record<string, any> }): Promise<Logro> => {
  const respuesta = await clienteAxios.post<Logro>("/logros", datos)
  return respuesta.data
}

export const otorgarLogro = async (logroId: string, miembroId: string): Promise<void> => {
  await clienteAxios.post(`/logros/${logroId}/otorgar`, { miembroId })
}
