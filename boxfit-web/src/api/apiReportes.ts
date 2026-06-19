import clienteAxios from "./clienteAxios"

export const descargarReporteRiesgo = async (): Promise<Blob> => {
  const respuesta = await clienteAxios.get("/reportes/miembros-riesgo/pdf", { responseType: "blob" })
  return respuesta.data
}

export const descargarReporteCompleto = async (): Promise<Blob> => {
  const respuesta = await clienteAxios.get("/reportes/completo/pdf", { responseType: "blob" })
  return respuesta.data
}
