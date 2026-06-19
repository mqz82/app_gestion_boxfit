import { useState, useEffect, type FormEvent } from "react"
import { Input } from "@/componentes/ui/input"
import { Label } from "@/componentes/ui/label"
import { Button } from "@/componentes/ui/button"
import type { Entrenador } from "@/tipos"

interface FormularioEntrenadorProps {
  entrenador?: Entrenador | null
  alGuardar: (datos: { nombre: string; apellido: string; correo: string; contrasena?: string }) => void
  cargando?: boolean
}

export default function FormularioEntrenador({ entrenador, alGuardar, cargando = false }: FormularioEntrenadorProps) {
  const [nombre, setNombre] = useState("")
  const [apellido, setApellido] = useState("")
  const [correo, setCorreo] = useState("")
  const [contrasena, setContrasena] = useState("")

  useEffect(() => {
    if (entrenador) {
      setNombre(entrenador.nombre)
      setApellido(entrenador.apellido)
      setCorreo(entrenador.correo)
    }
  }, [entrenador])

  const manejarEnvio = (e: FormEvent) => {
    e.preventDefault()
    const datos: { nombre: string; apellido: string; correo: string; contrasena?: string } = { nombre, apellido, correo }
    if (!entrenador) {
      datos.contrasena = contrasena
    }
    alGuardar(datos)
  }

  return (
    <form onSubmit={manejarEnvio} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2">
          <Label htmlFor="nombreEnt">Nombre *</Label>
          <Input id="nombreEnt" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
        </div>
        <div className="space-y-2">
          <Label htmlFor="apellidoEnt">Apellido *</Label>
          <Input id="apellidoEnt" value={apellido} onChange={(e) => setApellido(e.target.value)} required />
        </div>
      </div>
      <div className="space-y-2">
        <Label htmlFor="correoEnt">Correo *</Label>
        <Input id="correoEnt" type="email" value={correo} onChange={(e) => setCorreo(e.target.value)} required />
      </div>
      {!entrenador && (
        <div className="space-y-2">
          <Label htmlFor="contrasenaEnt">Contraseña *</Label>
          <Input id="contrasenaEnt" type="password" value={contrasena} onChange={(e) => setContrasena(e.target.value)} required minLength={6} />
        </div>
      )}
      <Button type="submit" className="w-full" disabled={cargando}>
        {cargando ? "Guardando..." : entrenador ? "Actualizar entrenador" : "Crear entrenador"}
      </Button>
    </form>
  )
}
