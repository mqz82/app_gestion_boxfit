import { useState, type FormEvent } from "react"
import { useAutenticacion } from "@/contexto/ContextoAutenticacion"
import { Button } from "@/componentes/ui/button"
import { Input } from "@/componentes/ui/input"
import { Label } from "@/componentes/ui/label"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/componentes/ui/card"
import { toast } from "sonner"
import { Dumbbell } from "lucide-react"

export default function PaginaLogin() {
  const { login } = useAutenticacion()
  const [correo, setCorreo] = useState("")
  const [contrasena, setContrasena] = useState("")
  const [cargando, setCargando] = useState(false)

  const manejarEnvio = async (e: FormEvent) => {
    e.preventDefault()
    setCargando(true)
    try {
      await login(correo, contrasena)
      toast.success("Inicio de sesión exitoso")
    } catch {
      toast.error("Credenciales inválidas")
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-muted/40 p-4">
      <Card className="w-full max-w-sm">
        <CardHeader className="text-center">
          <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-primary">
            <Dumbbell className="h-6 w-6 text-primary-foreground" />
          </div>
          <CardTitle className="text-2xl">BoxFit</CardTitle>
          <CardDescription>Panel del Dueño</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={manejarEnvio} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="correo">Correo electrónico</Label>
              <Input
                id="correo"
                type="email"
                placeholder="dueno@boxfit.com"
                value={correo}
                onChange={(e) => setCorreo(e.target.value)}
                required
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="contrasena">Contraseña</Label>
              <Input
                id="contrasena"
                type="password"
                value={contrasena}
                onChange={(e) => setContrasena(e.target.value)}
                required
              />
            </div>
            <Button type="submit" className="w-full" disabled={cargando}>
              {cargando ? "Iniciando sesión..." : "Iniciar sesión"}
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}
