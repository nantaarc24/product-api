package com.tecylab.product_api.dto;

import com.tecylab.product_api.model.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductResponse(
        @Schema(
                description = "Identificador único del producto",
                example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        Long id,
        @Schema(
                description = "Nombre del producto",
                example = "Galletas",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 100
        )
        String name,
        @Schema(
                description = "Precio del producto",
                example = "1.35",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maximum = "100000.00"
        )
        Double price,
        @Schema(
                description = "Cantidad disponible del producto",
                example = "10",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minimum = "0"
        )
        Integer quantity,
        @Schema(
                description = "Estado del producto",
                example = "ACTIVO",
                requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"ACTIVO", "INACTIVO"}
        )
        Status status

) {

}
