import clienteAxios from "./clienteAxios"
import type { RespuestaLogin } from "@/tipos"

export const iniciarSesion = async (correo: string, contrasena: string): Promise<RespuestaLogin> => {
  const respuesta = await clienteAxios.post<RespuestaLogin>("/autenticacion/login", { correo, contrasena })
  return respuesta.data
}
