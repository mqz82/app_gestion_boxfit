import clienteAxios from "./clienteAxios"

export interface Horario {
  id: string
  diaSemana: string
  hora: string
  nombreClase: string
}

export const listarHorarios = async (): Promise<Horario[]> => {
  const respuesta = await clienteAxios.get<Horario[]>("/horarios")
  return respuesta.data
}

export const crearHorario = async (datos: { diaSemana: string; hora: string; nombreClase: string }): Promise<Horario> => {
  const respuesta = await clienteAxios.post<Horario>("/horarios", datos)
  return respuesta.data
}

export const actualizarHorario = async (id: string, datos: { diaSemana: string; hora: string; nombreClase: string }): Promise<Horario> => {
  const respuesta = await clienteAxios.put<Horario>(`/horarios/${id}`, datos)
  return respuesta.data
}

export const eliminarHorario = async (id: string): Promise<void> => {
  await clienteAxios.delete(`/horarios/${id}`)
}
