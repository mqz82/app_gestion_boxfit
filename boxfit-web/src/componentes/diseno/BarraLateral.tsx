import { NavLink, useLocation } from "react-router-dom"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { cn } from "@/lib/utilidades"
import { LayoutDashboard, Users, Dumbbell, Library, UserCog, CalendarCheck, FileBarChart } from "lucide-react"

interface EnlaceNavProps {
  href: string
  icono: React.ReactNode
  etiqueta: string
}

function EnlaceNav({ href, icono, etiqueta }: EnlaceNavProps) {
  const location = useLocation()
  const activo = location.pathname === href || location.pathname.startsWith(href + "/")

  return (
    <NavLink
      to={href}
      className={cn(
        "flex items-center gap-3 rounded-lg px-3 py-2 text-sm transition-colors",
        activo
          ? "bg-primary/10 text-primary font-medium"
          : "text-muted-foreground hover:bg-accent hover:text-accent-foreground"
      )}
    >
      {icono}
      {etiqueta}
    </NavLink>
  )
}

export default function BarraLateral() {
  const { rol } = useAutenticacion()

  const enlacesBase: EnlaceNavProps[] = [
    { href: "/panel", icono: <LayoutDashboard className="h-4 w-4" />, etiqueta: "Panel" },
    { href: "/miembros", icono: <Users className="h-4 w-4" />, etiqueta: "Miembros" },
    { href: "/rutinas", icono: <Library className="h-4 w-4" />, etiqueta: "Rutinas" },
    { href: "/asistencias", icono: <CalendarCheck className="h-4 w-4" />, etiqueta: "Asistencias" },
  ]

  const enlacesDueno: EnlaceNavProps[] = [
    { href: "/entrenadores", icono: <UserCog className="h-4 w-4" />, etiqueta: "Entrenadores" },
    { href: "/reportes", icono: <FileBarChart className="h-4 w-4" />, etiqueta: "Reportes" },
  ]

  const enlaces = rol === "DUENO" ? [...enlacesBase, ...enlacesDueno] : enlacesBase

  return (
    <aside className="hidden border-r bg-muted/40 md:flex md:w-56 md:flex-col md:fixed md:inset-y-0">
      <div className="flex h-14 items-center gap-2 border-b px-4">
        <Dumbbell className="h-5 w-5 text-primary" />
        <span className="font-bold text-lg">BoxFit</span>
      </div>
      <nav className="flex-1 space-y-1 p-3">
        {enlaces.map((enlace) => (
          <EnlaceNav key={enlace.href} {...enlace} />
        ))}
      </nav>
    </aside>
  )
}
