import { Link } from "react-router-dom"
import { Button } from "@/componentes/ui/button"

export default function PaginaNoEncontrada() {
  return (
    <div className="flex flex-col items-center justify-center min-h-[50vh] gap-4">
      <h1 className="text-6xl font-bold text-muted-foreground">404</h1>
      <p className="text-muted-foreground">Página no encontrada</p>
      <Button asChild>
        <Link to="/miembros">Volver al inicio</Link>
      </Button>
    </div>
  )
}
