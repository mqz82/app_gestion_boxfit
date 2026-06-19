import { useState } from "react"
import { descargarReporteRiesgo, descargarReporteCompleto } from "@/api/apiReportes"
import { Button } from "@/componentes/ui/button"
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Download, AlertTriangle, FileText } from "lucide-react"
import { toast } from "sonner"

export default function PaginaReportes() {
  const [descargando, setDescargando] = useState<string | null>(null)

  const descargar = async (tipo: "riesgo" | "completo") => {
    try {
      setDescargando(tipo)
      let blob: Blob
      let nombre: string
      if (tipo === "riesgo") {
        blob = await descargarReporteRiesgo()
        nombre = "miembros-riesgo.pdf"
      } else {
        blob = await descargarReporteCompleto()
        nombre = "reporte-completo.pdf"
      }

      const url = window.URL.createObjectURL(blob)
      const a = document.createElement("a")
      a.href = url
      a.download = nombre
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
      toast.success("Reporte descargado")
    } catch {
      toast.error("Error al descargar reporte")
    } finally {
      setDescargando(null)
    }
  }

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Reportes</h1>
        <p className="text-muted-foreground">Exportá datos del gimnasio en PDF</p>
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <AlertTriangle className="h-5 w-5 text-destructive" />
              Miembros en riesgo
            </CardTitle>
            <CardDescription>
              Listado de miembros con score de riesgo de abandono
            </CardDescription>
          </CardHeader>
          <CardFooter>
            <Button
              onClick={() => descargar("riesgo")}
              disabled={descargando === "riesgo"}
              className="w-full"
            >
              <Download className="mr-2 h-4 w-4" />
              {descargando === "riesgo" ? "Descargando..." : "Descargar PDF"}
            </Button>
          </CardFooter>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <FileText className="h-5 w-5" />
              Reporte completo
            </CardTitle>
            <CardDescription>
              Reporte con estadísticas y listado completo de miembros
            </CardDescription>
          </CardHeader>
          <CardFooter>
            <Button
              onClick={() => descargar("completo")}
              disabled={descargando === "completo"}
              variant="outline"
              className="w-full"
            >
              <Download className="mr-2 h-4 w-4" />
              {descargando === "completo" ? "Descargando..." : "Descargar PDF"}
            </Button>
          </CardFooter>
        </Card>
      </div>
    </div>
  )
}
