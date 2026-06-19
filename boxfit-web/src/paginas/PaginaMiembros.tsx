import { useState, useEffect, useCallback } from "react"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { listarMiembros, crearMiembro, actualizarMiembro, desactivarMiembro } from "@/api/apiMiembros"
import type { Miembro } from "@/tipos"
import { Button } from "@/componentes/ui/button"
import { Badge } from "@/componentes/ui/badge"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Plus, Pencil, Trash2 } from "lucide-react"
import { toast } from "sonner"
import TablaDatos from "@/componentes/TablaDatos"
import DialogoConfirmacion from "@/componentes/DialogoConfirmacion"
import FormularioMiembro from "@/componentes/FormularioMiembro"

export default function PaginaMiembros() {
  const { rol } = useAutenticacion()
  const [miembros, setMiembros] = useState<Miembro[]>([])
  const [busqueda, setBusqueda] = useState("")
  const [cargando, setCargando] = useState(true)
  const [cargandoAccion, setCargandoAccion] = useState(false)
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [miembroEditar, setMiembroEditar] = useState<Miembro | null>(null)
  const [confirmacionAbierta, setConfirmacionAbierta] = useState(false)
  const [miembroADesactivar, setMiembroADesactivar] = useState<Miembro | null>(null)

  const esDueno = rol === "DUENO"

  const cargarMiembros = useCallback(async () => {
    try {
      setCargando(true)
      const datos = await listarMiembros(busqueda || undefined)
      setMiembros(datos)
    } catch {
      toast.error("Error al cargar miembros")
    } finally {
      setCargando(false)
    }
  }, [busqueda])

  useEffect(() => {
    cargarMiembros()
  }, [cargarMiembros])

  const manejarCrear = () => {
    setMiembroEditar(null)
    setDialogoAbierto(true)
  }

  const manejarEditar = (miembro: Miembro) => {
    setMiembroEditar(miembro)
    setDialogoAbierto(true)
  }

  const manejarGuardar = async (datos: { nombre: string; apellido: string; correo: string; telefono: string; fechaIngreso: string; fechaNacimiento: string }) => {
    try {
      setCargandoAccion(true)
      if (miembroEditar) {
        await actualizarMiembro(miembroEditar.id, datos)
        toast.success("Miembro actualizado")
      } else {
        await crearMiembro(datos)
        toast.success("Miembro creado")
      }
      setDialogoAbierto(false)
      cargarMiembros()
    } catch {
      toast.error("Error al guardar miembro")
    } finally {
      setCargandoAccion(false)
    }
  }

  const manejarDesactivar = (miembro: Miembro) => {
    setMiembroADesactivar(miembro)
    setConfirmacionAbierta(true)
  }

  const confirmarDesactivar = async () => {
    if (!miembroADesactivar) return
    try {
      setCargandoAccion(true)
      await desactivarMiembro(miembroADesactivar.id)
      toast.success("Miembro desactivado")
      setConfirmacionAbierta(false)
      cargarMiembros()
    } catch {
      toast.error("Error al desactivar miembro")
    } finally {
      setCargandoAccion(false)
    }
  }

  const columnas = [
    { clave: "nombre", encabezado: "Nombre", render: (m: Miembro) => `${m.nombre} ${m.apellido}` },
    { clave: "correo", encabezado: "Correo" },
    { clave: "telefono", encabezado: "Teléfono" },
    { clave: "fechaIngreso", encabezado: "Fecha Ingreso" },
    {
      clave: "activo",
      encabezado: "Estado",
      render: (m: Miembro) => (
        <Badge variant={m.activo ? "success" : "secondary"}>
          {m.activo ? "Activo" : "Inactivo"}
        </Badge>
      ),
    },
    ...(esDueno
      ? [
          {
            clave: "acciones",
            encabezado: "Acciones",
            render: (m: Miembro) => (
              <div className="flex gap-1">
                <Button variant="ghost" size="icon" onClick={() => manejarEditar(m)} title="Editar">
                  <Pencil className="h-4 w-4" />
                </Button>
                <Button variant="ghost" size="icon" onClick={() => manejarDesactivar(m)} title="Desactivar">
                  <Trash2 className="h-4 w-4 text-destructive" />
                </Button>
              </div>
            ),
          },
        ]
      : []),
  ]

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Miembros</h1>
          <p className="text-muted-foreground">Gestioná los miembros de tu gimnasio</p>
        </div>
        {esDueno && (
          <Button onClick={manejarCrear}>
            <Plus className="mr-2 h-4 w-4" />
            Nuevo miembro
          </Button>
        )}
      </div>
      <TablaDatos
        columnas={columnas}
        datos={miembros}
        busqueda={busqueda}
        alCambiarBusqueda={setBusqueda}
        placeholderBusqueda="Buscar por nombre o apellido..."
        estaCargando={cargando}
      />
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{miembroEditar ? "Editar miembro" : "Nuevo miembro"}</DialogTitle>
          </DialogHeader>
          <FormularioMiembro miembro={miembroEditar} alGuardar={manejarGuardar} cargando={cargandoAccion} />
        </DialogContent>
      </Dialog>
      <DialogoConfirmacion
        abierto={confirmacionAbierta}
        titulo="Desactivar miembro"
        mensaje={`¿Estás seguro de desactivar a ${miembroADesactivar?.nombre} ${miembroADesactivar?.apellido}?`}
        alConfirmar={confirmarDesactivar}
        alCancelar={() => setConfirmacionAbierta(false)}
        cargando={cargandoAccion}
      />
    </div>
  )
}
