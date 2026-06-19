import { useState, useEffect } from "react"
import { useNavigate } from "react-router-dom"
import { obtenerDashboardSuperAdmin } from "@/api/apiSuperAdmin"
import { seleccionarGimnasio } from "@/api/apiGimnasios"
import { Card, CardContent, CardHeader, CardTitle } from "@/componentes/ui/card"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/componentes/ui/table"
import { Button } from "@/componentes/ui/button"
import { Badge } from "@/componentes/ui/badge"
import { Building2, Users, UserCheck, LogIn } from "lucide-react"

export default function PaginaDashboardSuperAdmin() {
  const [dashboard, setDashboard] = useState<any>(null)
  const navigate = useNavigate()

  useEffect(() => {
    obtenerDashboardSuperAdmin().then(setDashboard)
  }, [])

  const entrarGimnasio = async (id: string) => {
    const { token } = await seleccionarGimnasio(id)
    localStorage.setItem("token", token)
    localStorage.setItem("rol", "DUENO")
    window.location.href = "/miembros"
  }

  if (!dashboard) return <div className="text-muted-foreground">Cargando...</div>

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Panel SuperAdmin</h1>
        <p className="text-muted-foreground">Vista global de todos los gimnasios</p>
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Total Gimnasios</CardTitle>
            <Building2 className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent><div className="text-2xl font-bold">{dashboard.totalGimnasios}</div></CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Gimnasios Activos</CardTitle>
            <Building2 className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent><div className="text-2xl font-bold">{dashboard.gimnasiosActivos}</div></CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Total Miembros</CardTitle>
            <Users className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent><div className="text-2xl font-bold">{dashboard.totalMiembros}</div></CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Miembros Activos</CardTitle>
            <UserCheck className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent><div className="text-2xl font-bold">{dashboard.miembrosActivos}</div></CardContent>
        </Card>
      </div>
      <div className="rounded-md border">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Nombre</TableHead>
              <TableHead>Plan</TableHead>
              <TableHead>Miembros</TableHead>
              <TableHead>Acciones</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {dashboard.gimnasios.map((g: any) => (
              <TableRow key={g.id}>
                <TableCell className="font-medium">{g.nombre}</TableCell>
                <TableCell><Badge variant="outline">{g.plan}</Badge></TableCell>
                <TableCell>{g.miembrosActivos}</TableCell>
                <TableCell>
                  <Button variant="outline" size="sm" onClick={() => entrarGimnasio(g.id)}>
                    <LogIn className="mr-1 h-3 w-3" />Entrar
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </div>
    </div>
  )
}
