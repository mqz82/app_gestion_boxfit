import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { Button } from "@/componentes/ui/button"
import { LogOut, Menu, Dumbbell } from "lucide-react"

export default function Encabezado() {
  const { nombre, cerrarSesion } = useAutenticacion()

  return (
    <header className="flex h-14 items-center gap-4 border-b bg-background px-4 md:px-6">
      <Button variant="ghost" size="icon" className="md:hidden">
        <Menu className="h-5 w-5" />
      </Button>
      <div className="flex items-center gap-2 md:hidden">
        <Dumbbell className="h-5 w-5 text-primary" />
        <span className="font-bold text-lg">BoxFit</span>
      </div>
      <div className="flex-1" />
      <span className="text-sm text-muted-foreground hidden md:inline">{nombre}</span>
      <Button variant="ghost" size="icon" onClick={cerrarSesion} title="Cerrar sesión">
        <LogOut className="h-4 w-4" />
      </Button>
    </header>
  )
}
