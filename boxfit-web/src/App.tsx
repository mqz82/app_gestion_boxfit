import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom"
import { ProveedorAutenticacion } from "@/contexto/ContextoAutenticacion"
import ContenedorPrincipal from "@/componentes/diseno/ContenedorPrincipal"
import PaginaLogin from "@/paginas/PaginaLogin"
import PanelControl from "@/paginas/PanelControl"
import PaginaMiembros from "@/paginas/PaginaMiembros"
import PaginaRutinas from "@/paginas/PaginaRutinas"
import PaginaEntrenadores from "@/paginas/PaginaEntrenadores"
import PaginaAsistencias from "@/paginas/PaginaAsistencias"
import PaginaReportes from "@/paginas/PaginaReportes"
import PaginaNoEncontrada from "@/paginas/PaginaNoEncontrada"
import PaginaDashboardMiembro from "@/paginas/PaginaDashboardMiembro"
import PaginaRutinaDelDiaMiembro from "@/paginas/PaginaRutinaDelDiaMiembro"
import PaginaMisLogros from "@/paginas/PaginaMisLogros"
import PaginaMisEncuestas from "@/paginas/PaginaMisEncuestas"
import PaginaEncuestas from "@/paginas/PaginaEncuestas"
import PaginaDashboardSuperAdmin from "@/paginas/PaginaDashboardSuperAdmin"
import PaginaGimnasios from "@/paginas/PaginaGimnasios"
import PaginaHorarios from "@/paginas/PaginaHorarios"
import { Toaster } from "@/componentes/ui/sonner"

export default function App() {
  return (
    <BrowserRouter>
      <ProveedorAutenticacion>
        <Routes>
          <Route path="/login" element={<PaginaLogin />} />
          <Route element={<ContenedorPrincipal />}>
            <Route path="/" element={<Navigate to="/miembros" replace />} />
            <Route path="/panel" element={<PanelControl />} />
            <Route path="/miembros" element={<PaginaMiembros />} />
            <Route path="/rutinas" element={<PaginaRutinas />} />
            <Route path="/entrenadores" element={<PaginaEntrenadores />} />
            <Route path="/asistencias" element={<PaginaAsistencias />} />
            <Route path="/reportes" element={<PaginaReportes />} />
            <Route path="/dashboard" element={<PaginaDashboardMiembro />} />
            <Route path="/rutina-del-dia" element={<PaginaRutinaDelDiaMiembro />} />
            <Route path="/mis-logros" element={<PaginaMisLogros />} />
            <Route path="/mis-encuestas" element={<PaginaMisEncuestas />} />
            <Route path="/encuestas" element={<PaginaEncuestas />} />
            <Route path="/superadmin" element={<PaginaDashboardSuperAdmin />} />
            <Route path="/gimnasios" element={<PaginaGimnasios />} />
            <Route path="/horarios" element={<PaginaHorarios />} />
          </Route>
          <Route path="*" element={<PaginaNoEncontrada />} />
        </Routes>
        <Toaster />
      </ProveedorAutenticacion>
    </BrowserRouter>
  )
}
