import { useState, useEffect, useCallback } from "react"
import { listarEncuestas, crearEncuesta, enviarEncuesta } from "@/api/apiEncuestas"
import { listarMiembros } from "@/api/apiMiembros"
import { Button } from "@/componentes/ui/button"
import { Input } from "@/componentes/ui/input"
import { Card, CardContent, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Plus, Send, Trash2, ClipboardList } from "lucide-react"
import { toast } from "sonner"
import type { Miembro } from "@/tipos"

interface PreguntaLocal { texto: string; tipo: string }

export default function PaginaEncuestas() {
  const [encuestas, setEncuestas] = useState<any[]>([])
  const [miembros, setMiembros] = useState<Miembro[]>([])
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [envioAbierto, setEnvioAbierto] = useState(false)
  const [encuestaAEnviar, setEncuestaAEnviar] = useState<any>(null)
  const [titulo, setTitulo] = useState("")
  const [preguntas, setPreguntas] = useState<PreguntaLocal[]>([])
  const [seleccionados, setSeleccionados] = useState<Set<string>>(new Set())
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    const [datosEncuestas, datosMiembros] = await Promise.all([listarEncuestas(), listarMiembros()])
    setEncuestas(datosEncuestas)
    setMiembros(datosMiembros)
  }, [])

  useEffect(() => { cargar() }, [cargar])

  const agregarPregunta = () => setPreguntas([...preguntas, { texto: "", tipo: "1-5" }])
  const quitarPregunta = (i: number) => setPreguntas(preguntas.filter((_, idx) => idx !== i))
  const actualizarPregunta = (i: number, campo: keyof PreguntaLocal, valor: string) => {
    const nuevo = [...preguntas]
    nuevo[i] = { ...nuevo[i], [campo]: valor }
    setPreguntas(nuevo)
  }

  const manejarCrear = async () => {
    try {
      setGuardando(true)
      await crearEncuesta({ titulo, preguntas })
      toast.success("Encuesta creada")
      setDialogoAbierto(false)
      setTitulo("")
      setPreguntas([])
      cargar()
    } catch { toast.error("Error al crear encuesta") } finally { setGuardando(false) }
  }

  const manejarEnviar = async () => {
    if (!encuestaAEnviar) return
    try {
      setGuardando(true)
      await enviarEncuesta(encuestaAEnviar.id, Array.from(seleccionados))
      toast.success("Encuesta enviada")
      setEnvioAbierto(false)
    } catch { toast.error("Error al enviar") } finally { setGuardando(false) }
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Encuestas</h1>
          <p className="text-muted-foreground">Creá y enviá encuestas a tus miembros</p>
        </div>
        <Button onClick={() => setDialogoAbierto(true)}><Plus className="mr-2 h-4 w-4" />Nueva encuesta</Button>
      </div>
      {encuestas.length === 0 ? (
        <Card><CardContent className="py-8 text-center text-muted-foreground">No hay encuestas</CardContent></Card>
      ) : (
        <div className="grid gap-3">
          {encuestas.map((e) => (
            <Card key={e.id}>
              <CardContent className="flex items-center justify-between py-4">
                <div className="flex items-center gap-3">
                  <ClipboardList className="h-5 w-5 text-primary" />
                  <div>
                    <p className="font-medium">{e.titulo}</p>
                    <p className="text-sm text-muted-foreground">{e.preguntas.length} preguntas</p>
                  </div>
                </div>
                <Button variant="outline" size="sm" onClick={() => { setEncuestaAEnviar(e); setSeleccionados(new Set()); setEnvioAbierto(true) }}>
                  <Send className="mr-1 h-3 w-3" />Enviar
                </Button>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent className="max-w-2xl">
          <DialogHeader><DialogTitle>Nueva encuesta</DialogTitle></DialogHeader>
          <div className="space-y-4">
            <Input placeholder="Título de la encuesta" value={titulo} onChange={(e) => setTitulo(e.target.value)} />
            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <p className="text-sm font-medium">Preguntas</p>
                <Button type="button" variant="outline" size="sm" onClick={agregarPregunta}><Plus className="mr-1 h-3 w-3" />Agregar</Button>
              </div>
              {preguntas.map((p, i) => (
                <div key={i} className="flex items-center gap-2 border rounded-md p-2">
                  <Input className="flex-1" placeholder="Texto de la pregunta" value={p.texto} onChange={(e) => actualizarPregunta(i, "texto", e.target.value)} />
                  <select className="h-9 rounded-md border border-input bg-transparent px-2 text-sm" value={p.tipo} onChange={(e) => actualizarPregunta(i, "tipo", e.target.value)}>
                    <option value="1-5">1-5</option>
                    <option value="abierta">Texto</option>
                  </select>
                  <Button variant="ghost" size="icon" onClick={() => quitarPregunta(i)}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                </div>
              ))}
            </div>
          </div>
          <Button onClick={manejarCrear} disabled={guardando} className="w-full">{guardando ? "Creando..." : "Crear encuesta"}</Button>
        </DialogContent>
      </Dialog>
      <Dialog open={envioAbierto} onOpenChange={setEnvioAbierto}>
        <DialogContent>
          <DialogHeader><DialogTitle>Enviar encuesta: {encuestaAEnviar?.titulo}</DialogTitle></DialogHeader>
          <div className="space-y-2 max-h-64 overflow-y-auto">
            {miembros.map((m) => (
              <label key={m.id} className={`flex items-center gap-2 rounded-md border p-2 cursor-pointer hover:bg-accent ${seleccionados.has(m.id) ? "bg-accent" : ""}`}>
                <input type="checkbox" checked={seleccionados.has(m.id)} onChange={(e) => {
                  const nuevo = new Set(seleccionados)
                  e.target.checked ? nuevo.add(m.id) : nuevo.delete(m.id)
                  setSeleccionados(nuevo)
                }} />
                {m.nombre} {m.apellido}
              </label>
            ))}
          </div>
          <Button onClick={manejarEnviar} disabled={guardando} className="w-full">{guardando ? "Enviando..." : "Enviar"}</Button>
        </DialogContent>
      </Dialog>
    </div>
  )
}
