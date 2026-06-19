import { useState, useEffect, type FormEvent } from "react"
import { Input } from "@/componentes/ui/input"
import { Label } from "@/componentes/ui/label"
import { Button } from "@/componentes/ui/button"
import type { Miembro } from "@/tipos"

interface FormularioMiembroProps {
  miembro?: Miembro | null
  alGuardar: (datos: { nombre: string; apellido: string; correo: string; telefono: string; fechaIngreso: string; fechaNacimiento: string; fechaExpiracionMembresia?: string; planMembresia?: string; contrasena?: string }) => void
  cargando?: boolean
}

export default function FormularioMiembro({ miembro, alGuardar, cargando = false }: FormularioMiembroProps) {
  const [nombre, setNombre] = useState("")
  const [apellido, setApellido] = useState("")
  const [correo, setCorreo] = useState("")
  const [telefono, setTelefono] = useState("")
  const [fechaIngreso, setFechaIngreso] = useState("")
  const [fechaNacimiento, setFechaNacimiento] = useState("")
  const [fechaExpiracion, setFechaExpiracion] = useState("")
  const [planMembresia, setPlanMembresia] = useState("MENSUAL")
  const [contrasena, setContrasena] = useState("")

  useEffect(() => {
    if (miembro) {
      setNombre(miembro.nombre)
      setApellido(miembro.apellido)
      setCorreo(miembro.correo)
      setTelefono(miembro.telefono)
      setFechaIngreso(miembro.fechaIngreso || "")
      setFechaNacimiento(miembro.fechaNacimiento || "")
      setFechaExpiracion((miembro as any).fechaExpiracionMembresia || "")
      setPlanMembresia((miembro as any).planMembresia || "MENSUAL")
      setContrasena("")
    }
  }, [miembro])

  const manejarEnvio = (e: FormEvent) => {
    e.preventDefault()
    alGuardar({ nombre, apellido, correo, telefono, fechaIngreso, fechaNacimiento, fechaExpiracionMembresia: fechaExpiracion, planMembresia, contrasena: contrasena || undefined })
  }

  return (
    <form onSubmit={manejarEnvio} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2">
          <Label htmlFor="nombre">Nombre *</Label>
          <Input id="nombre" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
        </div>
        <div className="space-y-2">
          <Label htmlFor="apellido">Apellido *</Label>
          <Input id="apellido" value={apellido} onChange={(e) => setApellido(e.target.value)} required />
        </div>
        <div className="space-y-2">
          <Label htmlFor="correo">Correo</Label>
          <Input id="correo" type="email" value={correo} onChange={(e) => setCorreo(e.target.value)} />
        </div>
        <div className="space-y-2">
          <Label htmlFor="telefono">Teléfono</Label>
          <Input id="telefono" value={telefono} onChange={(e) => setTelefono(e.target.value)} />
        </div>
        <div className="space-y-2">
          <Label htmlFor="fechaIngreso">Fecha de ingreso</Label>
          <Input id="fechaIngreso" type="date" value={fechaIngreso} onChange={(e) => setFechaIngreso(e.target.value)} />
        </div>
        <div className="space-y-2">
          <Label htmlFor="fechaNacimiento">Fecha de nacimiento</Label>
          <Input id="fechaNacimiento" type="date" value={fechaNacimiento} onChange={(e) => setFechaNacimiento(e.target.value)} />
        </div>
        <div className="space-y-2 col-span-2">
          <Label>Plan de membresía</Label>
          <select
            className="flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-sm shadow-sm"
            value={planMembresia}
            onChange={(e) => setPlanMembresia(e.target.value)}
          >
            <option value="MENSUAL">Mensual</option>
            <option value="TRIMESTRAL">Trimestral</option>
            <option value="SEMESTRAL">Semestral</option>
            <option value="ANUAL">Anual</option>
          </select>
        </div>
        <div className="space-y-2">
          <Label htmlFor="fechaExpiracion">Vencimiento membresía</Label>
          <Input id="fechaExpiracion" type="date" value={fechaExpiracion} onChange={(e) => setFechaExpiracion(e.target.value)} />
        </div>
        {!miembro && (
          <div className="space-y-2 col-span-2">
            <Label htmlFor="contrasena">Contraseña (opcional, se autogenera si se deja vacía)</Label>
            <Input id="contrasena" type="text" value={contrasena} onChange={(e) => setContrasena(e.target.value)} placeholder="Dejar vacío para autogenerar" />
          </div>
        )}
      </div>
      <Button type="submit" className="w-full" disabled={cargando}>
        {cargando ? "Guardando..." : miembro ? "Actualizar miembro" : "Crear miembro"}
      </Button>
    </form>
  )
}
