import { useState, useEffect, useCallback } from "react"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { listarMiembros, crearMiembro, actualizarMiembro, desactivarMiembro } from "@/api/apiMiembros"
import { enviarAlerta } from "@/api/apiNotificaciones"
import type { Miembro } from "@/tipos"
import { Button } from "@/componentes/ui/button"
import { Badge } from "@/componentes/ui/badge"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Plus, Pencil, Trash2, Send } from "lucide-react"
import { toast } from "sonner"
import { Input } from "@/componentes/ui/input"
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
  const [alertaAbierta, setAlertaAbierta] = useState(false)
  const [miembroAlerta, setMiembroAlerta] = useState<Miembro | null>(null)
  const [asuntoAlerta, setAsuntoAlerta] = useState("")
  const [mensajeAlerta, setMensajeAlerta] = useState("")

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
        const respuesta = await crearMiembro(datos)
        if (respuesta.contrasenaGenerada) {
          toast.success(`Miembro creado. Contraseña: ${respuesta.contrasenaGenerada}`, { duration: 15000 })
        } else {
          toast.success("Miembro creado")
        }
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

  const manejarAlerta = (miembro: Miembro) => {
    setMiembroAlerta(miembro)
    setAsuntoAlerta("Te extrañamos en el box")
    setMensajeAlerta(`Hola ${miembro.nombre}, notamos que hace tiempo no venís al box. ¿Todo bien? ¡Te esperamos!`)
    setAlertaAbierta(true)
  }

  const enviarEmailAlerta = async () => {
    if (!miembroAlerta) return
    try {
      setCargandoAccion(true)
      await enviarAlerta(miembroAlerta.id, asuntoAlerta, mensajeAlerta)
      toast.success("Alerta enviada")
      setAlertaAbierta(false)
    } catch {
      toast.error("Error al enviar alerta")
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
      clave: "riesgo", encabezado: "Riesgo",
      render: (m: Miembro) => {
        const score = (m as any).scoreRiesgo
        if (score == null) return <span className="text-muted-foreground text-sm">--</span>
        const color = score < 30 ? "bg-red-100 text-red-800" : score < 60 ? "bg-yellow-100 text-yellow-800" : "bg-green-100 text-green-800"
        const nivel = score < 30 ? "Alto" : score < 60 ? "Medio" : "Bajo"
        return <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${color}`}>{score} - {nivel}</span>
      },
    },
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
                <Button variant="ghost" size="icon" onClick={() => manejarAlerta(m)} title="Enviar alerta">
                  <Send className="h-4 w-4" />
                </Button>
              </div>
            ),
          },
        ]
      : [
          {
            clave: "acciones",
            encabezado: "",
            render: () => null,
          },
        ]),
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
      <Dialog open={alertaAbierta} onOpenChange={setAlertaAbierta}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Enviar alerta a {miembroAlerta?.nombre}</DialogTitle>
          </DialogHeader>
          <div className="space-y-4">
            <div className="space-y-2">
              <label className="text-sm font-medium">Asunto</label>
              <Input value={asuntoAlerta} onChange={(e) => setAsuntoAlerta(e.target.value)} />
            </div>
            <div className="space-y-2">
              <label className="text-sm font-medium">Mensaje</label>
              <Input value={mensajeAlerta} onChange={(e) => setMensajeAlerta(e.target.value)} />
            </div>
          </div>
          <div className="flex justify-end gap-2 mt-4">
            <Button variant="outline" onClick={() => setAlertaAbierta(false)}>Cancelar</Button>
            <Button onClick={enviarEmailAlerta} disabled={cargandoAccion}>
              {cargandoAccion ? "Enviando..." : "Enviar"}
            </Button>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  )
}
