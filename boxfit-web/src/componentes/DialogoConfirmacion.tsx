import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/componentes/ui/dialog"
import { Button } from "@/componentes/ui/button"

interface DialogoConfirmacionProps {
  abierto: boolean
  titulo: string
  mensaje: string
  alConfirmar: () => void
  alCancelar: () => void
  cargando?: boolean
  variante?: "destructive" | "default"
}

export default function DialogoConfirmacion({
  abierto,
  titulo,
  mensaje,
  alConfirmar,
  alCancelar,
  cargando = false,
  variante = "destructive",
}: DialogoConfirmacionProps) {
  return (
    <Dialog open={abierto} onOpenChange={(abierto) => { if (!abierto) alCancelar() }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{titulo}</DialogTitle>
        </DialogHeader>
        <p className="text-sm text-muted-foreground">{mensaje}</p>
        <div className="flex justify-end gap-2">
          <Button variant="outline" onClick={alCancelar} disabled={cargando}>
            Cancelar
          </Button>
          <Button variant={variante} onClick={alConfirmar} disabled={cargando}>
            {cargando ? "Procesando..." : "Confirmar"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
