import { useState, useEffect, useCallback } from "react"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { listarRutinas, crearRutina, actualizarRutina, eliminarRutina } from "@/api/apiRutinas"
import { listarEntrenadores } from "@/api/apiEntrenadores"
import type { Rutina, Entrenador } from "@/tipos"
import { Button } from "@/componentes/ui/button"
import { Badge } from "@/componentes/ui/badge"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Plus, Pencil, Trash2 } from "lucide-react"
import { toast } from "sonner"
import TablaDatos from "@/componentes/TablaDatos"
import DialogoConfirmacion from "@/componentes/DialogoConfirmacion"
import FormularioRutina from "@/componentes/FormularioRutina"

const TIPOS_WOD_COLOR: Record<string, "default" | "secondary" | "outline"> = {
  AMRAP: "default", EMOM: "secondary", FOR_TIME: "outline",
}

export default function PaginaRutinas() {
  const { rol } = useAutenticacion()
  const [rutinas, setRutinas] = useState<Rutina[]>([])
  const [entrenadores, setEntrenadores] = useState<Entrenador[]>([])
  const [cargando, setCargando] = useState(true)
  const [cargandoAccion, setCargandoAccion] = useState(false)
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [rutinaEditar, setRutinaEditar] = useState<Rutina | null>(null)
  const [confirmacionAbierta, setConfirmacionAbierta] = useState(false)
  const [rutinaAEliminar, setRutinaAEliminar] = useState<Rutina | null>(null)

  const esDueno = rol === "DUENO"
  const puedeCrear = rol === "DUENO" || rol === "ENTRENADOR"

  const cargarDatos = useCallback(async () => {
    try {
      setCargando(true)
      const [datosRutinas, datosEntrenadores] = await Promise.all([
        listarRutinas(),
        listarEntrenadores(),
      ])
      setRutinas(datosRutinas)
      setEntrenadores(datosEntrenadores)
    } catch {
      toast.error("Error al cargar datos")
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => { cargarDatos() }, [cargarDatos])

  const manejarCrear = () => { setRutinaEditar(null); setDialogoAbierto(true) }
  const manejarEditar = (r: Rutina) => { setRutinaEditar(r); setDialogoAbierto(true) }
  const manejarEliminarClick = (r: Rutina) => { setRutinaAEliminar(r); setConfirmacionAbierta(true) }

  const manejarGuardar = async (datos: Parameters<typeof crearRutina>[0]) => {
    try {
      setCargandoAccion(true)
      if (rutinaEditar) {
        await actualizarRutina(rutinaEditar.id, datos)
        toast.success("Rutina actualizada")
      } else {
        await crearRutina(datos)
        toast.success("Rutina creada")
      }
      setDialogoAbierto(false)
      cargarDatos()
    } catch {
      toast.error("Error al guardar rutina")
    } finally {
      setCargandoAccion(false)
    }
  }

  const confirmarEliminar = async () => {
    if (!rutinaAEliminar) return
    try {
      setCargandoAccion(true)
      await eliminarRutina(rutinaAEliminar.id)
      toast.success("Rutina eliminada")
      setConfirmacionAbierta(false)
      cargarDatos()
    } catch {
      toast.error("Error al eliminar rutina")
    } finally {
      setCargandoAccion(false)
    }
  }

  const columnas = [
    { clave: "nombre", encabezado: "Nombre" },
    {
      clave: "tipoWod", encabezado: "Tipo WOD",
      render: (r: Rutina) => <Badge variant={TIPOS_WOD_COLOR[r.tipoWod] || "secondary"}>{r.tipoWod}</Badge>,
    },
    { clave: "fechaProgramada", encabezado: "Fecha" },
    {
      clave: "acciones", encabezado: "Acciones",
      render: (r: Rutina) => (
        <div className="flex gap-1">
          {puedeCrear && (
            <Button variant="ghost" size="icon" onClick={() => manejarEditar(r)} title="Editar">
              <Pencil className="h-4 w-4" />
            </Button>
          )}
          {esDueno && (
            <Button variant="ghost" size="icon" onClick={() => manejarEliminarClick(r)} title="Eliminar">
              <Trash2 className="h-4 w-4 text-destructive" />
            </Button>
          )}
        </div>
      ),
    },
  ]

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Rutinas</h1>
          <p className="text-muted-foreground">Gestioná los WODs del gimnasio</p>
        </div>
        {puedeCrear && (
          <Button onClick={manejarCrear}><Plus className="mr-2 h-4 w-4" />Nueva rutina</Button>
        )}
      </div>
      <TablaDatos columnas={columnas} datos={rutinas} busqueda="" alCambiarBusqueda={() => {}} estaCargando={cargando} filaVacia="No hay rutinas" />
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>{rutinaEditar ? "Editar rutina" : "Nueva rutina"}</DialogTitle>
          </DialogHeader>
          <FormularioRutina rutina={rutinaEditar} entrenadores={entrenadores} alGuardar={manejarGuardar} cargando={cargandoAccion} />
        </DialogContent>
      </Dialog>
      <DialogoConfirmacion
        abierto={confirmacionAbierta}
        titulo="Eliminar rutina"
        mensaje={`¿Estás seguro de eliminar la rutina "${rutinaAEliminar?.nombre}"?`}
        alConfirmar={confirmarEliminar}
        alCancelar={() => setConfirmacionAbierta(false)}
        cargando={cargandoAccion}
      />
    </div>
  )
}
