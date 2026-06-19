import clienteAxios from "./clienteAxios"

export interface DashboardSuperAdmin {
  totalGimnasios: number
  gimnasiosActivos: number
  totalMiembros: number
  miembrosActivos: number
  gimnasios: {
    id: string
    nombre: string
    miembrosActivos: number
    plan: string
  }[]
}

export const obtenerDashboardSuperAdmin = async (): Promise<DashboardSuperAdmin> => {
  const respuesta = await clienteAxios.get<DashboardSuperAdmin>("/superadmin/dashboard")
  return respuesta.data
}
