import { useState, useEffect, useCallback } from "react"
import { listarEntrenadores, crearEntrenador, actualizarEntrenador, desactivarEntrenador } from "@/api/apiEntrenadores"
import type { Entrenador } from "@/tipos"
import { Button } from "@/componentes/ui/button"
import { Badge } from "@/componentes/ui/badge"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Plus, Pencil, Trash2 } from "lucide-react"
import { toast } from "sonner"
import TablaDatos from "@/componentes/TablaDatos"
import DialogoConfirmacion from "@/componentes/DialogoConfirmacion"
import FormularioEntrenador from "@/componentes/FormularioEntrenador"

export default function PaginaEntrenadores() {
  const [entrenadores, setEntrenadores] = useState<Entrenador[]>([])
  const [cargando, setCargando] = useState(true)
  const [cargandoAccion, setCargandoAccion] = useState(false)
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [entrenadorEditar, setEntrenadorEditar] = useState<Entrenador | null>(null)
  const [confirmacionAbierta, setConfirmacionAbierta] = useState(false)
  const [entrenadorADesactivar, setEntrenadorADesactivar] = useState<Entrenador | null>(null)

  const cargarEntrenadores = useCallback(async () => {
    try {
      setCargando(true)
      const datos = await listarEntrenadores()
      setEntrenadores(datos)
    } catch {
      toast.error("Error al cargar entrenadores")
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => { cargarEntrenadores() }, [cargarEntrenadores])

  const manejarCrear = () => { setEntrenadorEditar(null); setDialogoAbierto(true) }
  const manejarEditar = (e: Entrenador) => { setEntrenadorEditar(e); setDialogoAbierto(true) }
  const manejarDesactivarClick = (e: Entrenador) => { setEntrenadorADesactivar(e); setConfirmacionAbierta(true) }

  const manejarGuardar = async (datos: { nombre: string; apellido: string; correo: string; contrasena?: string }) => {
    try {
      setCargandoAccion(true)
      if (entrenadorEditar) {
        await actualizarEntrenador(entrenadorEditar.id, datos)
        toast.success("Entrenador actualizado")
      } else {
        await crearEntrenador(datos as { nombre: string; apellido: string; correo: string; contrasena: string })
        toast.success("Entrenador creado")
      }
      setDialogoAbierto(false)
      cargarEntrenadores()
    } catch {
      toast.error("Error al guardar entrenador")
    } finally {
      setCargandoAccion(false)
    }
  }

  const confirmarDesactivar = async () => {
    if (!entrenadorADesactivar) return
    try {
      setCargandoAccion(true)
      await desactivarEntrenador(entrenadorADesactivar.id)
      toast.success("Entrenador desactivado")
      setConfirmacionAbierta(false)
      cargarEntrenadores()
    } catch {
      toast.error("Error al desactivar entrenador")
    } finally {
      setCargandoAccion(false)
    }
  }

  const columnas = [
    { clave: "nombre", encabezado: "Nombre", render: (e: Entrenador) => `${e.nombre} ${e.apellido}` },
    { clave: "correo", encabezado: "Correo" },
    { clave: "activo", encabezado: "Estado", render: (e: Entrenador) => (
      <Badge variant={e.activo ? "success" : "secondary"}>{e.activo ? "Activo" : "Inactivo"}</Badge>
    )},
    { clave: "acciones", encabezado: "Acciones", render: (e: Entrenador) => (
      <div className="flex gap-1">
        <Button variant="ghost" size="icon" onClick={() => manejarEditar(e)} title="Editar"><Pencil className="h-4 w-4" /></Button>
        <Button variant="ghost" size="icon" onClick={() => manejarDesactivarClick(e)} title="Desactivar"><Trash2 className="h-4 w-4 text-destructive" /></Button>
      </div>
    )},
  ]

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Entrenadores</h1>
          <p className="text-muted-foreground">Gestioná los entrenadores del gimnasio</p>
        </div>
        <Button onClick={manejarCrear}><Plus className="mr-2 h-4 w-4" />Nuevo entrenador</Button>
      </div>
      <TablaDatos columnas={columnas} datos={entrenadores} busqueda="" alCambiarBusqueda={() => {}} estaCargando={cargando} />
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent>
          <DialogHeader><DialogTitle>{entrenadorEditar ? "Editar entrenador" : "Nuevo entrenador"}</DialogTitle></DialogHeader>
          <FormularioEntrenador entrenador={entrenadorEditar} alGuardar={manejarGuardar} cargando={cargandoAccion} />
        </DialogContent>
      </Dialog>
      <DialogoConfirmacion
        abierto={confirmacionAbierta}
        titulo="Desactivar entrenador"
        mensaje={`¿Estás seguro de desactivar a ${entrenadorADesactivar?.nombre} ${entrenadorADesactivar?.apellido}?`}
        alConfirmar={confirmarDesactivar}
        alCancelar={() => setConfirmacionAbierta(false)}
        cargando={cargandoAccion}
      />
    </div>
  )
}
