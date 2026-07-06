package com.boxfit.api.planessaas;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/planes-saas")
public class ControladorPlanSaaS {

    private final RepositorioPlanSaaS repositorioPlanSaaS;

    public ControladorPlanSaaS(RepositorioPlanSaaS repositorioPlanSaaS) {
        this.repositorioPlanSaaS = repositorioPlanSaaS;
    }

    @GetMapping
    public ResponseEntity<List<EntidadPlanSaaS>> listar() {
        return ResponseEntity.ok(repositorioPlanSaaS.findByActivoTrueOrderByOrdenAsc());
    }
}
