import { useState, useEffect } from "react"
import { obtenerDashboard } from "@/api/apiMiembros"
import { obtenerRutinaDelDia } from "@/api/apiRutinas"
import { listarEncuestasPendientes } from "@/api/apiEncuestas"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Badge } from "@/componentes/ui/badge"
import { Button } from "@/componentes/ui/button"
import { Link } from "react-router-dom"
import { Dumbbell, Flame, Trophy, Star, ClipboardList } from "lucide-react"

export default function PaginaDashboardMiembro() {
  const { nombre } = useAutenticacion()
  const [dashboard, setDashboard] = useState<any>(null)
  const [rutinaHoy, setRutinaHoy] = useState<any>(null)
  const [pendientes, setPendientes] = useState(0)

  useEffect(() => {
    Promise.all([
      obtenerDashboard(),
      obtenerRutinaDelDia().catch(() => null),
      listarEncuestasPendientes().catch(() => []),
    ]).then(([dash, rutina, encuestas]) => {
      setDashboard(dash)
      setRutinaHoy(rutina)
      setPendientes(encuestas.length)
    })
  }, [])

  if (!dashboard) return <div className="text-muted-foreground">Cargando...</div>

  const scoreColor = dashboard.score == null ? "text-muted-foreground" : dashboard.score < 30 ? "text-red-600" : dashboard.score < 60 ? "text-yellow-600" : "text-green-600"
  const scoreBadge = dashboard.score == null ? "secondary" : dashboard.score < 30 ? "destructive" : dashboard.score < 60 ? "outline" : "success"

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Hola, {dashboard.nombre}</h1>
        <p className="text-muted-foreground">Bienvenido a BoxFit</p>
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Racha</CardTitle>
            <Flame className="h-4 w-4 text-orange-500" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{dashboard.rachaActual} días</div>
            <p className="text-xs text-muted-foreground">seguidos</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Score</CardTitle>
            <Star className="h-4 w-4" />
          </CardHeader>
          <CardContent>
            <div className={`text-2xl font-bold ${scoreColor}`}>
              {dashboard.score ?? "--"}
            </div>
            <Badge variant={scoreBadge as any} className="text-xs">
              {dashboard.score == null ? "Sin datos" : dashboard.score < 30 ? "En riesgo" : dashboard.score < 60 ? "Regular" : "Saludable"}
            </Badge>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Nivel</CardTitle>
            <Trophy className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">Nivel {dashboard.nivel}</div>
            <p className="text-xs text-muted-foreground">{dashboard.badges} badges</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Encuestas</CardTitle>
            <ClipboardList className="h-4 w-4" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{pendientes}</div>
            <p className="text-xs text-muted-foreground">pendientes</p>
          </CardContent>
        </Card>
      </div>

      {rutinaHoy && (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Dumbbell className="h-5 w-5" /> Rutina de hoy
            </CardTitle>
            <CardDescription>{rutinaHoy.tipoWod} — {rutinaHoy.nombre}</CardDescription>
          </CardHeader>
          <CardContent>
            <Button variant="outline" asChild>
              <Link to="/rutina-del-dia">Ver rutina completa</Link>
            </Button>
          </CardContent>
        </Card>
      )}

      {pendientes > 0 && (
        <Card className="border-orange-200 bg-orange-50">
          <CardContent className="flex items-center justify-between py-4">
            <div>
              <p className="font-medium">Tenés {pendientes} encuesta{pendientes > 1 ? "s" : ""} pendiente{pendientes > 1 ? "s" : ""}</p>
              <p className="text-sm text-muted-foreground">Completalas para ayudar a tu box</p>
            </div>
            <Button asChild><Link to="/mis-encuestas">Responder</Link></Button>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
