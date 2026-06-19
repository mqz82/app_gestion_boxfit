import { useState, useEffect } from "react"
import { listarMiembros } from "@/api/apiMiembros"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/componentes/ui/card"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { Users, AlertTriangle, Dumbbell } from "lucide-react"

export default function PanelControl() {
  const { nombre } = useAutenticacion()
  const [totalMiembros, setTotalMiembros] = useState(0)
  const [enRiesgo, setEnRiesgo] = useState(0)
  const [promedioAsistencia, setPromedioAsistencia] = useState(0)

  useEffect(() => {
    listarMiembros().then((miembros) => {
      setTotalMiembros(miembros.length)
      const riesgo = miembros.filter((m) => (m as any).scoreRiesgo != null && (m as any).scoreRiesgo < 30).length
      setEnRiesgo(riesgo)
      const totalDias = miembros.reduce((sum, m) => sum + ((m as any).diasAsistidos30d || 0), 0)
      setPromedioAsistencia(miembros.length > 0 ? Math.round(totalDias / miembros.length) : 0)
    })
  }, [])

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Panel de Control</h1>
        <p className="text-muted-foreground">Bienvenido, {nombre}</p>
      </div>
      <div className="grid gap-4 md:grid-cols-3">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Total Miembros</CardTitle>
            <Users className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{totalMiembros}</div>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">En Riesgo</CardTitle>
            <AlertTriangle className="h-4 w-4 text-destructive" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-destructive">{enRiesgo}</div>
            <p className="text-xs text-muted-foreground">Score menor a 30</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Asistencia Promedio</CardTitle>
            <Dumbbell className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{promedioAsistencia}</div>
            <p className="text-xs text-muted-foreground">Días / últimos 30</p>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
