import { createContext, useContext, useState, useEffect, type ReactNode } from "react"
import { useNavigate } from "react-router-dom"
import { iniciarSesion } from "@/api/apiAutenticacion"

interface ContextoAutenticacionProps {
  token: string | null
  rol: string | null
  nombre: string | null
  estaAutenticado: boolean
  login: (correo: string, contrasena: string) => Promise<void>
  cerrarSesion: () => void
}

const ContextoAutenticacion = createContext<ContextoAutenticacionProps | undefined>(undefined)

export function ProveedorAutenticacion({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem("token"))
  const [rol, setRol] = useState<string | null>(localStorage.getItem("rol"))
  const [nombre, setNombre] = useState<string | null>(localStorage.getItem("nombre"))
  const navigate = useNavigate()

  const estaAutenticado = !!token

  useEffect(() => {
    if (token) {
      localStorage.setItem("token", token)
      localStorage.setItem("rol", rol ?? "")
      localStorage.setItem("nombre", nombre ?? "")
    }
  }, [token, rol, nombre])

  const login = async (correo: string, contrasena: string) => {
    const respuesta = await iniciarSesion(correo, contrasena)
    setToken(respuesta.token)
    setRol(respuesta.rol)
    setNombre(respuesta.nombre)
    navigate(respuesta.rol === "SUPER_ADMIN" ? "/superadmin" : "/miembros")
  }

  const cerrarSesion = () => {
    setToken(null)
    setRol(null)
    setNombre(null)
    localStorage.removeItem("token")
    localStorage.removeItem("rol")
    localStorage.removeItem("nombre")
    navigate("/login")
  }

  return (
    <ContextoAutenticacion.Provider value={{ token, rol, nombre, estaAutenticado, login, cerrarSesion }}>
      {children}
    </ContextoAutenticacion.Provider>
  )
}

export function useAutenticacion() {
  const contexto = useContext(ContextoAutenticacion)
  if (!contexto) {
    throw new Error("useAutenticacion debe usarse dentro de ProveedorAutenticacion")
  }
  return contexto
}
