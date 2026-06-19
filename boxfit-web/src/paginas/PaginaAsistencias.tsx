import { useState, useEffect, useCallback } from "react"
import { listarMiembros } from "@/api/apiMiembros"
import { listarAsistenciaHoy, registrarAsistencia, type RespuestaAsistenciaHoy } from "@/api/apiAsistencias"
import type { Miembro } from "@/tipos"
import { Button } from "@/componentes/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Checkbox } from "@/componentes/ui/checkbox"
import { toast } from "sonner"
import { Save } from "lucide-react"

export default function PaginaAsistencias() {
  const [miembros, setMiembros] = useState<Miembro[]>([])
  const [asistenciaHoy, setAsistenciaHoy] = useState<RespuestaAsistenciaHoy[]>([])
  const [seleccionados, setSeleccionados] = useState<Set<string>>(new Set())
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)

  const cargarDatos = useCallback(async () => {
    try {
      setCargando(true)
      const [datosMiembros, datosAsistencia] = await Promise.all([
        listarMiembros(),
        listarAsistenciaHoy(),
      ])
      setMiembros(datosMiembros)
      setAsistenciaHoy(datosAsistencia)
      setSeleccionados(new Set(datosAsistencia.map((a) => a.miembroId)))
    } catch {
      toast.error("Error al cargar datos")
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => { cargarDatos() }, [cargarDatos])

  const manejarToggle = (miembroId: string) => {
    if (asistenciaHoy.some((a) => a.miembroId === miembroId)) return
    const nuevos = new Set(seleccionados)
    if (nuevos.has(miembroId)) {
      nuevos.delete(miembroId)
    } else {
      nuevos.add(miembroId)
    }
    setSeleccionados(nuevos)
  }

  const manejarGuardar = async () => {
    try {
      setGuardando(true)
      const ids = Array.from(seleccionados).filter(
        (id) => !asistenciaHoy.some((a) => a.miembroId === id)
      )
      if (ids.length === 0) {
        toast.info("No hay cambios para guardar")
        return
      }
      await registrarAsistencia(ids)
      toast.success("Asistencia registrada")
      cargarDatos()
    } catch {
      toast.error("Error al registrar asistencia")
    } finally {
      setGuardando(false)
    }
  }

  if (cargando) {
    return <div className="text-muted-foreground">Cargando...</div>
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Asistencias</h1>
          <p className="text-muted-foreground">Registrá los miembros que asistieron hoy</p>
        </div>
        <Button onClick={manejarGuardar} disabled={guardando}>
          <Save className="mr-2 h-4 w-4" />
          {guardando ? "Guardando..." : "Guardar asistencia"}
        </Button>
      </div>
      <Card>
        <CardHeader>
          <CardTitle>Miembros activos</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid gap-2 sm:grid-cols-2 md:grid-cols-3">
            {miembros.map((miembro) => {
              const yaRegistrado = asistenciaHoy.some((a) => a.miembroId === miembro.id)
              return (
                <label
                  key={miembro.id}
                  className={`flex items-center gap-2 rounded-md border p-3 cursor-pointer transition-colors ${
                    yaRegistrado ? "bg-muted opacity-70" : "hover:bg-accent"
                  }`}
                >
                  <Checkbox
                    checked={seleccionados.has(miembro.id)}
                    onCheckedChange={() => manejarToggle(miembro.id)}
                    disabled={yaRegistrado}
                  />
                  <span className={yaRegistrado ? "text-muted-foreground" : ""}>
                    {miembro.nombre} {miembro.apellido}
                    {yaRegistrado && " ✓"}
                  </span>
                </label>
              )
            })}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
