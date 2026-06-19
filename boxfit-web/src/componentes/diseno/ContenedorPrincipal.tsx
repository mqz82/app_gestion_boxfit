import { Navigate, Outlet } from "react-router-dom"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import BarraLateral from "./BarraLateral"
import Encabezado from "./Encabezado"

export default function ContenedorPrincipal() {
  const { estaAutenticado } = useAutenticacion()

  if (!estaAutenticado) {
    return <Navigate to="/login" replace />
  }

  return (
    <div className="min-h-screen bg-background">
      <BarraLateral />
      <div className="md:pl-56">
        <Encabezado />
        <main className="p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
