import { useState, useEffect } from "react"
import { obtenerRutinaDelDia } from "@/api/apiRutinas"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Badge } from "@/componentes/ui/badge"
import { Dumbbell } from "lucide-react"

export default function PaginaRutinaDelDiaMiembro() {
  const [rutina, setRutina] = useState<any>(null)

  useEffect(() => {
    obtenerRutinaDelDia().then(setRutina).catch(() => setRutina(null))
  }, [])

  if (rutina === null) {
    return (
      <div className="space-y-4">
        <h1 className="text-2xl font-bold tracking-tight">Rutina del día</h1>
        <Card>
          <CardContent className="py-8 text-center text-muted-foreground">
            No hay rutina programada para hoy
          </CardContent>
        </Card>
      </div>
    )
  }

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">{rutina.nombre}</h1>
        <p className="text-muted-foreground flex items-center gap-2">
          <Dumbbell className="h-4 w-4" />
          <Badge variant="outline">{rutina.tipoWod}</Badge>
        </p>
      </div>
      {rutina.descripcion && (
        <Card>
          <CardHeader><CardTitle className="text-base">Descripción</CardTitle></CardHeader>
          <CardContent><p>{rutina.descripcion}</p></CardContent>
        </Card>
      )}
      {rutina.ejercicios && rutina.ejercicios.length > 0 && (
        <Card>
          <CardHeader><CardTitle className="text-base">Ejercicios</CardTitle></CardHeader>
          <CardContent>
            <div className="space-y-3">
              {rutina.ejercicios.map((ej: any, i: number) => (
                <div key={i} className="flex items-center justify-between border-b pb-2">
                  <div>
                    <p className="font-medium">{ej.nombre}</p>
                    {ej.notas && <p className="text-sm text-muted-foreground">{ej.notas}</p>}
                  </div>
                  <div className="text-sm text-right">
                    {ej.repeticiones > 0 && <p>{ej.repeticiones} reps</p>}
                    {ej.peso > 0 && <p>{ej.peso} kg</p>}
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      )}
      {rutina.urlVideo && (
        <Card>
          <CardHeader><CardTitle className="text-base">Video</CardTitle></CardHeader>
          <CardContent>
            <div className="aspect-video">
              <iframe
                src={rutina.urlVideo.replace("watch?v=", "embed/")}
                className="w-full h-full rounded-md"
                allowFullScreen
              />
            </div>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
