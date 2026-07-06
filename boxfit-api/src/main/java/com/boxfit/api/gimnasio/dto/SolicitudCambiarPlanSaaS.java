package com.boxfit.api.gimnasio.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class SolicitudCambiarPlanSaaS {

    @NotNull
    private UUID planSaaSId;

    public UUID getPlanSaaSId() {
        return planSaaSId;
    }

    public void setPlanSaaSId(UUID planSaaSId) {
        this.planSaaSId = planSaaSId;
    }
}
