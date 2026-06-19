import { Input } from "@/componentes/ui/input"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/componentes/ui/table"
import { Search } from "lucide-react"
import type { ReactNode } from "react"

interface Columna<T> {
  clave: string
  encabezado: string
  render?: (item: T) => ReactNode
}

interface TablaDatosProps<T> {
  columnas: Columna<T>[]
  datos: T[]
  busqueda: string
  alCambiarBusqueda: (valor: string) => void
  placeholderBusqueda?: string
  estaCargando?: boolean
  filaVacia?: ReactNode
}

export default function TablaDatos<T extends { id: string }>({
  columnas,
  datos,
  busqueda,
  alCambiarBusqueda,
  placeholderBusqueda = "Buscar...",
  estaCargando = false,
  filaVacia,
}: TablaDatosProps<T>) {
  return (
    <div className="space-y-4">
      <div className="relative">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
        <Input
          placeholder={placeholderBusqueda}
          value={busqueda}
          onChange={(e) => alCambiarBusqueda(e.target.value)}
          className="pl-9 max-w-sm"
        />
      </div>
      <div className="rounded-md border">
        <Table>
          <TableHeader>
            <TableRow>
              {columnas.map((col) => (
                <TableHead key={col.clave}>{col.encabezado}</TableHead>
              ))}
            </TableRow>
          </TableHeader>
          <TableBody>
            {estaCargando ? (
              <TableRow>
                <TableCell colSpan={columnas.length} className="h-24 text-center">
                  Cargando...
                </TableCell>
              </TableRow>
            ) : datos.length === 0 ? (
              <TableRow>
                <TableCell colSpan={columnas.length} className="h-24 text-center">
                  {filaVacia || "No se encontraron resultados"}
                </TableCell>
              </TableRow>
            ) : (
              datos.map((item) => (
                <TableRow key={item.id}>
                  {columnas.map((col) => (
                    <TableCell key={col.clave}>
                      {col.render ? col.render(item) : String(item[col.clave as keyof T] ?? "")}
                    </TableCell>
                  ))}
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  )
}
