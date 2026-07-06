package com.boxfit.api.membresia.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class SolicitudCongelarMembresia {

    @NotNull
    private LocalDate desde;

    @NotNull
    private LocalDate hasta;

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }
    public LocalDate getHasta() { return hasta; }
    public void setHasta(LocalDate hasta) { this.hasta = hasta; }
}
