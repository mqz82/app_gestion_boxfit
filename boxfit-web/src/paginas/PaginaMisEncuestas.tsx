import { useState, useEffect } from "react"
import { listarEncuestasPendientes, obtenerEncuesta, responderEncuesta } from "@/api/apiEncuestas"
import { Card, CardContent, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Button } from "@/componentes/ui/button"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { toast } from "sonner"
import { ClipboardList } from "lucide-react"

export default function PaginaMisEncuestas() {
  const [pendientes, setPendientes] = useState<any[]>([])
  const [encuestaActual, setEncuestaActual] = useState<any>(null)
  const [respuestas, setRespuestas] = useState<Record<number, string>>({})
  const [enviando, setEnviando] = useState(false)

  const cargar = () => {
    listarEncuestasPendientes().then(setPendientes).catch(() => {})
  }

  useEffect(() => { cargar() }, [])

  const manejarAbrir = async (id: string) => {
    const encuesta = await obtenerEncuesta(id)
    setEncuestaActual(encuesta)
    setRespuestas({})
  }

  const manejarResponder = async () => {
    try {
      setEnviando(true)
      const resp = Object.entries(respuestas).map(([idx, valor]) => ({
        preguntaIdx: parseInt(idx),
        valor,
      }))
      await responderEncuesta(encuestaActual.id, resp)
      toast.success("Encuesta respondida")
      setEncuestaActual(null)
      cargar()
    } catch {
      toast.error("Error al enviar respuestas")
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Mis Encuestas</h1>
        <p className="text-muted-foreground">Encuestas pendientes por responder</p>
      </div>
      {pendientes.length === 0 ? (
        <Card>
          <CardContent className="py-8 text-center text-muted-foreground">
            No tenés encuestas pendientes
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-3">
          {pendientes.map((p) => (
            <Card key={p.id} className="cursor-pointer hover:bg-accent" onClick={() => manejarAbrir(p.id)}>
              <CardContent className="flex items-center justify-between py-4">
                <div className="flex items-center gap-3">
                  <ClipboardList className="h-5 w-5 text-primary" />
                  <div>
                    <p className="font-medium">{p.titulo}</p>
                    <p className="text-sm text-muted-foreground">{p.totalPreguntas} preguntas</p>
                  </div>
                </div>
                <Button variant="outline" size="sm">Responder</Button>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
      <Dialog open={!!encuestaActual} onOpenChange={() => setEncuestaActual(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>{encuestaActual?.titulo}</DialogTitle></DialogHeader>
          <div className="space-y-4">
            {encuestaActual?.preguntas.map((p: any, i: number) => (
              <div key={i} className="space-y-2">
                <p className="font-medium text-sm">{p.texto}</p>
                {p.tipo === "abierta" ? (
                  <textarea
                    className="w-full rounded-md border border-input bg-transparent px-3 py-2 text-sm min-h-[80px]"
                    value={respuestas[i] || ""}
                    onChange={(e) => setRespuestas({ ...respuestas, [i]: e.target.value })}
                  />
                ) : (
                  <div className="flex gap-2">
                    {[1, 2, 3, 4, 5].map((n) => (
                      <Button
                        key={n}
                        variant={respuestas[i] === String(n) ? "default" : "outline"}
                        size="sm"
                        onClick={() => setRespuestas({ ...respuestas, [i]: String(n) })}
                      >
                        {n}
                      </Button>
                    ))}
                  </div>
                )}
              </div>
            ))}
          </div>
          <Button onClick={manejarResponder} disabled={enviando} className="w-full">
            {enviando ? "Enviando..." : "Enviar respuestas"}
          </Button>
        </DialogContent>
      </Dialog>
    </div>
  )
}
