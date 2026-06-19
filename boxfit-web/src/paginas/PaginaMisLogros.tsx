import { useState, useEffect } from "react"
import { listarMisLogros } from "@/api/apiLogros"
import { Card, CardContent, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Trophy } from "lucide-react"

export default function PaginaMisLogros() {
  const [logros, setLogros] = useState<any[]>([])

  useEffect(() => {
    listarMisLogros().then(setLogros)
  }, [])

  const obtenidos = logros.filter((l) => l.obtenido).length
  const nivel = 1 + Math.floor(obtenidos / 3)
  const progreso = obtenidos % 3

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Mis Logros</h1>
        <p className="text-muted-foreground">Badges y niveles ganados</p>
      </div>
      <Card>
        <CardContent className="pt-6">
          <div className="flex items-center gap-6">
            <div className="flex h-20 w-20 items-center justify-center rounded-full bg-primary/10">
              <Trophy className="h-10 w-10 text-primary" />
            </div>
            <div>
              <p className="text-3xl font-bold">Nivel {nivel}</p>
              <p className="text-muted-foreground">{obtenidos} badges · {progreso}/3 para nivel {nivel + 1}</p>
              <div className="mt-2 h-2 w-full rounded-full bg-muted">
                <div className="h-2 rounded-full bg-primary" style={{ width: `${(progreso / 3) * 100}%` }} />
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
      <div className="grid gap-3 sm:grid-cols-2">
        {logros.map((logro) => (
          <Card key={logro.id} className={!logro.obtenido ? "opacity-40" : ""}>
            <CardContent className="flex items-center gap-3 pt-6">
              <span className="text-3xl">{logro.icono || "🏅"}</span>
              <div>
                <p className="font-medium">{logro.nombre}</p>
                <p className="text-sm text-muted-foreground">{logro.descripcion}</p>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  )
}
