import { useState, useEffect, useCallback } from "react"
import { listarGimnasios, crearGimnasio, actualizarGimnasio, seleccionarGimnasio } from "@/api/apiGimnasios"
import { Button } from "@/componentes/ui/button"
import { Input } from "@/componentes/ui/input"
import { Badge } from "@/componentes/ui/badge"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/componentes/ui/select"
import { Card, CardContent } from "@/componentes/ui/card"
import { Plus, Pencil, LogIn, Building2 } from "lucide-react"
import { toast } from "sonner"

const PLANES = ["FREE", "STARTER", "PRO", "ENTERPRISE"]

export default function PaginaGimnasios() {
  const [gimnasios, setGimnasios] = useState<any[]>([])
  const [dialogoAbierto, setDialogoAbierto] = useState(false)
  const [gimnasioEditar, setGimnasioEditar] = useState<any>(null)
  const [nombre, setNombre] = useState("")
  const [email, setEmail] = useState("")
  const [telefono, setTelefono] = useState("")
  const [plan, setPlan] = useState("FREE")
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => { listarGimnasios().then(setGimnasios) }, [])

  useEffect(() => { cargar() }, [cargar])

  const abrirCrear = () => { setGimnasioEditar(null); setNombre(""); setEmail(""); setTelefono(""); setPlan("FREE"); setDialogoAbierto(true) }
  const abrirEditar = (g: any) => { setGimnasioEditar(g); setNombre(g.nombre); setEmail(g.emailContacto || ""); setTelefono(g.telefono || ""); setPlan(g.plan); setDialogoAbierto(true) }

  const manejarGuardar = async () => {
    try {
      setGuardando(true)
      if (gimnasioEditar) {
        await actualizarGimnasio(gimnasioEditar.id, { nombre, emailContacto: email, telefono, plan })
        toast.success("Gimnasio actualizado")
      } else {
        await crearGimnasio({ nombre, emailContacto: email, telefono, plan })
        toast.success("Gimnasio creado")
      }
      setDialogoAbierto(false)
      cargar()
    } catch { toast.error("Error al guardar") } finally { setGuardando(false) }
  }

  const entrarGimnasio = async (id: string) => {
    const { token } = await seleccionarGimnasio(id)
    localStorage.setItem("token", token)
    localStorage.setItem("rol", "DUENO")
    window.location.href = "/miembros"
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Gimnasios</h1>
          <p className="text-muted-foreground">Gestión de gimnasios</p>
        </div>
        <Button onClick={abrirCrear}><Plus className="mr-2 h-4 w-4" />Nuevo gimnasio</Button>
      </div>
      <div className="grid gap-3">
        {gimnasios.map((g) => (
          <Card key={g.id}>
            <CardContent className="flex items-center justify-between py-4">
              <div className="flex items-center gap-3">
                <Building2 className="h-5 w-5 text-primary" />
                <div>
                  <p className="font-medium">{g.nombre}</p>
                  <p className="text-sm text-muted-foreground">{g.miembrosActivos ?? 0} miembros · <Badge variant="outline" className="text-xs">{g.plan}</Badge></p>
                </div>
              </div>
              <div className="flex gap-1">
                <Button variant="ghost" size="icon" onClick={() => abrirEditar(g)}><Pencil className="h-4 w-4" /></Button>
                <Button variant="outline" size="sm" onClick={() => entrarGimnasio(g.id)}><LogIn className="mr-1 h-3 w-3" />Entrar</Button>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
      <Dialog open={dialogoAbierto} onOpenChange={setDialogoAbierto}>
        <DialogContent>
          <DialogHeader><DialogTitle>{gimnasioEditar ? "Editar gimnasio" : "Nuevo gimnasio"}</DialogTitle></DialogHeader>
          <div className="space-y-4">
            <Input placeholder="Nombre" value={nombre} onChange={(e) => setNombre(e.target.value)} />
            <Input placeholder="Email de contacto" value={email} onChange={(e) => setEmail(e.target.value)} />
            <Input placeholder="Teléfono" value={telefono} onChange={(e) => setTelefono(e.target.value)} />
            <Select value={plan} onValueChange={setPlan}>
              <SelectTrigger><SelectValue /></SelectTrigger>
              <SelectContent>
                {PLANES.map((p) => <SelectItem key={p} value={p}>{p}</SelectItem>)}
              </SelectContent>
            </Select>
          </div>
          <Button onClick={manejarGuardar} disabled={guardando} className="w-full">{guardando ? "Guardando..." : "Guardar"}</Button>
        </DialogContent>
      </Dialog>
    </div>
  )
}
