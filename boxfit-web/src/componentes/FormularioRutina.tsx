import { useState, useEffect, type FormEvent } from "react"
import { Input } from "@/componentes/ui/input"
import { Label } from "@/componentes/ui/label"
import { Button } from "@/componentes/ui/button"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/componentes/ui/select"
import { Plus, Trash2 } from "lucide-react"
import type { Rutina, Entrenador } from "@/tipos"

interface EjercicioFormulario {
  nombre: string
  repeticiones: number
  peso: number
  notas: string
}

interface FormularioRutinaProps {
  rutina?: Rutina | null
  entrenadores: Entrenador[]
  alGuardar: (datos: {
    nombre: string
    descripcion: string
    tipoWod: string
    ejercicios: EjercicioFormulario[]
    urlVideo: string
    fechaProgramada: string
    entrenadorId: string
  }) => void
  cargando?: boolean
}

const TIPOS_WOD = ["AMRAP", "EMOM", "FOR_TIME", "AMRAP_EMOM", "TABATA", "RFT", "CHIPPER", "LADDER", "OTHER"]

export default function FormularioRutina({ rutina, entrenadores, alGuardar, cargando = false }: FormularioRutinaProps) {
  const [nombre, setNombre] = useState("")
  const [descripcion, setDescripcion] = useState("")
  const [tipoWod, setTipoWod] = useState("")
  const [ejercicios, setEjercicios] = useState<EjercicioFormulario[]>([])
  const [urlVideo, setUrlVideo] = useState("")
  const [fechaProgramada, setFechaProgramada] = useState("")
  const [entrenadorId, setEntrenadorId] = useState("")

  useEffect(() => {
    if (rutina) {
      setNombre(rutina.nombre)
      setDescripcion(rutina.descripcion)
      setTipoWod(rutina.tipoWod)
      setEjercicios(rutina.ejercicios)
      setUrlVideo(rutina.urlVideo)
      setFechaProgramada(rutina.fechaProgramada || "")
      setEntrenadorId(rutina.entrenadorId || "")
    }
  }, [rutina])

  const agregarEjercicio = () => {
    setEjercicios([...ejercicios, { nombre: "", repeticiones: 0, peso: 0, notas: "" }])
  }

  const quitarEjercicio = (indice: number) => {
    setEjercicios(ejercicios.filter((_, i) => i !== indice))
  }

  const actualizarEjercicio = (indice: number, campo: keyof EjercicioFormulario, valor: string | number) => {
    const nuevos = ejercicios.map((ej, i) => (i === indice ? { ...ej, [campo]: valor } : ej))
    setEjercicios(nuevos)
  }

  const manejarEnvio = (e: FormEvent) => {
    e.preventDefault()
    alGuardar({ nombre, descripcion, tipoWod, ejercicios, urlVideo, fechaProgramada, entrenadorId })
  }

  return (
    <form onSubmit={manejarEnvio} className="space-y-4">
      <div className="space-y-2">
        <Label htmlFor="nombre">Nombre *</Label>
        <Input id="nombre" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
      </div>
      <div className="space-y-2">
        <Label htmlFor="descripcion">Descripción</Label>
        <Input id="descripcion" value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2">
          <Label>Tipo WOD *</Label>
          <Select value={tipoWod} onValueChange={setTipoWod} required>
            <SelectTrigger><SelectValue placeholder="Seleccionar tipo" /></SelectTrigger>
            <SelectContent>
              {TIPOS_WOD.map((t) => (
                <SelectItem key={t} value={t}>{t}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
        <div className="space-y-2">
          <Label htmlFor="fechaProgramada">Fecha programada</Label>
          <Input id="fechaProgramada" type="date" value={fechaProgramada} onChange={(e) => setFechaProgramada(e.target.value)} />
        </div>
      </div>
      <div className="space-y-2">
        <Label>Entrenador</Label>
        <Select value={entrenadorId} onValueChange={setEntrenadorId}>
          <SelectTrigger><SelectValue placeholder="Seleccionar entrenador" /></SelectTrigger>
          <SelectContent>
            {entrenadores.map((e) => (
              <SelectItem key={e.id} value={e.id}>{e.nombre} {e.apellido}</SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>
      <div className="space-y-2">
        <Label htmlFor="urlVideo">URL del video</Label>
        <Input id="urlVideo" value={urlVideo} onChange={(e) => setUrlVideo(e.target.value)} placeholder="https://youtube.com/..." />
      </div>
      <div className="space-y-2">
        <div className="flex items-center justify-between">
          <Label>Ejercicios</Label>
          <Button type="button" variant="outline" size="sm" onClick={agregarEjercicio}>
            <Plus className="mr-1 h-3 w-3" />
            Agregar
          </Button>
        </div>
        {ejercicios.length === 0 && <p className="text-sm text-muted-foreground">No hay ejercicios</p>}
        <div className="space-y-3">
          {ejercicios.map((ej, i) => (
            <div key={i} className="flex items-end gap-2 border rounded-md p-3">
              <div className="flex-1 space-y-1">
                <Input
                  placeholder="Nombre del ejercicio"
                  value={ej.nombre}
                  onChange={(e) => actualizarEjercicio(i, "nombre", e.target.value)}
                  required
                  className="h-8 text-sm"
                />
                <div className="flex gap-2">
                  <Input
                    type="number"
                    placeholder="Reps"
                    value={ej.repeticiones || ""}
                    onChange={(e) => actualizarEjercicio(i, "repeticiones", Number(e.target.value))}
                    className="h-8 text-sm w-20"
                  />
                  <Input
                    type="number"
                    placeholder="Peso"
                    value={ej.peso || ""}
                    onChange={(e) => actualizarEjercicio(i, "peso", Number(e.target.value))}
                    className="h-8 text-sm w-20"
                  />
                  <Input
                    placeholder="Notas"
                    value={ej.notas}
                    onChange={(e) => actualizarEjercicio(i, "notas", e.target.value)}
                    className="h-8 text-sm flex-1"
                  />
                </div>
              </div>
              <Button type="button" variant="ghost" size="icon" onClick={() => quitarEjercicio(i)} className="h-8 w-8">
                <Trash2 className="h-4 w-4 text-destructive" />
              </Button>
            </div>
          ))}
        </div>
      </div>
      <Button type="submit" className="w-full" disabled={cargando}>
        {cargando ? "Guardando..." : rutina ? "Actualizar rutina" : "Crear rutina"}
      </Button>
    </form>
  )
}
