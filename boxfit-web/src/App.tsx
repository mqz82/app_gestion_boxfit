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
          </Route>
          <Route path="*" element={<PaginaNoEncontrada />} />
        </Routes>
        <Toaster />
      </ProveedorAutenticacion>
    </BrowserRouter>
  )
}
