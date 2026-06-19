import clienteAxios from "./clienteAxios"

export interface Pregunta {
  texto: string
  tipo: string
}

export interface Encuesta {
  id: string
  titulo: string
  preguntas: Pregunta[]
  activa: boolean
}

export interface EncuestaPendiente {
  id: string
  titulo: string
  totalPreguntas: number
}

export const listarEncuestas = async (): Promise<Encuesta[]> => {
  const respuesta = await clienteAxios.get<Encuesta[]>("/encuestas")
  return respuesta.data
}

export const obtenerEncuesta = async (id: string): Promise<Encuesta> => {
  const respuesta = await clienteAxios.get<Encuesta>(`/encuestas/${id}`)
  return respuesta.data
}

export const crearEncuesta = async (datos: { titulo: string; preguntas: Pregunta[] }): Promise<Encuesta> => {
  const respuesta = await clienteAxios.post<Encuesta>("/encuestas", datos)
  return respuesta.data
}

export const enviarEncuesta = async (id: string, miembrosIds: string[]): Promise<void> => {
  await clienteAxios.post(`/encuestas/${id}/enviar`, { miembrosIds })
}

export const listarEncuestasPendientes = async (): Promise<EncuestaPendiente[]> => {
  const respuesta = await clienteAxios.get<EncuestaPendiente[]>("/encuestas/pendientes")
  return respuesta.data
}

export const responderEncuesta = async (id: string, respuestas: { preguntaIdx: number; valor: string }[]): Promise<void> => {
  await clienteAxios.post(`/encuestas/${id}/responder`, { respuestas })
}
