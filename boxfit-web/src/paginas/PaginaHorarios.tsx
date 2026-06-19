import { useState, useEffect, useCallback } from "react"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { listarHorarios, crearHorario, actualizarHorario, eliminarHorario, type Horario } from "@/api/apiHorarios"
import { Button } from "@/componentes/ui/button"
import { Input } from "@/componentes/ui/input"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/componentes/ui/select"
import { Pencil, Trash2, Plus } from "lucide-react"
import { toast } from "sonner"

const DIAS = ["LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO"]

export default function PaginaHorarios() {
  const { rol } = useAutenticacion()
  const [horarios, setHorarios] = useState<Horario[]>([])
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [horarioEditar, setHorarioEditar] = useState<Horario | null>(null)
  const [diaSemana, setDiaSemana] = useState("")
  const [hora, setHora] = useState("")
  const [nombreClase, setNombreClase] = useState("")
  const [guardando, setGuardando] = useState(false)
  const puedeEditar = rol === "DUENO" || rol === "ENTRENADOR"

  const cargar = useCallback(async () => { listarHorarios().then(setHorarios).catch(() => {}) }, [])
  useEffect(() => { cargar() }, [cargar])

  const abrirCrear = (dia: string, horaSlot: string) => {
    setHorarioEditar(null); setDiaSemana(dia); setHora(horaSlot); setNombreClase(""); setDialogoAbierto(true)
  }
  const abrirEditar = (h: Horario) => {
    setHorarioEditar(h); setDiaSemana(h.diaSemana); setHora(h.hora); setNombreClase(h.nombreClase); setDialogoAbierto(true)
  }

  const manejarGuardar = async () => {
    try {
      setGuardando(true)
      if (horarioEditar) {
        await actualizarHorario(horarioEditar.id, { diaSemana, hora, nombreClase })
        toast.success("Horario actualizado")
      } else {
        await crearHorario({ diaSemana, hora, nombreClase })
        toast.success("Horario creado")
      }
      setDialogoAbierto(false)
      cargar()
    } catch { toast.error("Error al guardar") } finally { setGuardando(false) }
  }

  const manejarEliminar = async (id: string) => {
    try { await eliminarHorario(id); toast.success("Horario eliminado"); cargar() } catch { toast.error("Error al eliminar") }
  }

  const HORAS = [...new Set(horarios.map(h => h.hora).filter(Boolean))].sort()

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Horarios</h1>
        <p className="text-muted-foreground">Grilla semanal de clases</p>
      </div>
      <div className="overflow-x-auto rounded-md border">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b bg-muted/50">
              <th className="p-2 text-left font-medium w-20"></th>
              {DIAS.map(d => <th key={d} className="p-2 text-center font-medium">{d.charAt(0) + d.slice(1,3).toLowerCase()}</th>)}
            </tr>
          </thead>
          <tbody>
            {HORAS.map(horaSlot => (
              <tr key={horaSlot} className="border-b">
                <td className="p-2 font-medium text-muted-foreground">{horaSlot.substring(0, 5)}</td>
                {DIAS.map(dia => {
                  const clase = horarios.find(h => h.diaSemana === dia && h.hora === horaSlot)
                  return (
                    <td key={dia} className="p-1 text-center">
                      {clase ? (
                        <div className="bg-primary/10 rounded-md px-2 py-1 text-xs group relative">
                          <span className="font-medium">{clase.nombreClase}</span>
                          {puedeEditar && (
                            <div className="hidden group-hover:flex absolute top-0 right-0 gap-0.5">
                              <Button variant="ghost" size="icon" className="h-5 w-5" onClick={() => abrirEditar(clase)}><Pencil className="h-3 w-3" /></Button>
                              <Button variant="ghost" size="icon" className="h-5 w-5" onClick={() => manejarEliminar(clase.id)}><Trash2 className="h-3 w-3 text-destructive" /></Button>
                            </div>
                          )}
                        </div>
                      ) : puedeEditar ? (
                        <Button variant="ghost" size="sm" className="h-6 w-full opacity-0 hover:opacity-100 text-xs" onClick={() => abrirCrear(dia, horaSlot)}>
                          <Plus className="h-3 w-3" />
                        </Button>
                      ) : null}
                    </td>
                  )
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent>
          <DialogHeader><DialogTitle>{horarioEditar ? "Editar clase" : "Nueva clase"}</DialogTitle></DialogHeader>
          <div className="space-y-4">
            <Select value={diaSemana} onValueChange={setDiaSemana}>
              <SelectTrigger><SelectValue placeholder="Día" /></SelectTrigger>
              <SelectContent>{DIAS.map(d => <SelectItem key={d} value={d}>{d.charAt(0)+d.slice(1).toLowerCase()}</SelectItem>)}</SelectContent>
            </Select>
            <Input type="time" value={hora} onChange={(e) => setHora(e.target.value + ":00")} />
            <Input placeholder="Nombre de la clase" value={nombreClase} onChange={(e) => setNombreClase(e.target.value)} />
          </div>
          <Button onClick={manejarGuardar} disabled={guardando} className="w-full">{guardando ? "Guardando..." : "Guardar"}</Button>
        </DialogContent>
      </Dialog>
    </div>
  )
}
