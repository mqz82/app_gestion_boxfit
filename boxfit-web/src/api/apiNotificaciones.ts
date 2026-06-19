import clienteAxios from "./clienteAxios"

export const enviarAlerta = async (miembroId: string, asunto: string, mensaje: string): Promise<void> => {
  await clienteAxios.post("/notificaciones/enviar-alerta", { miembroId, asunto, mensaje })
}
