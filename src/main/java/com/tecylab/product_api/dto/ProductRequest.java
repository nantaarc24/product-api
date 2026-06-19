package com.tecylab.product_api.dto;

import com.tecylab.product_api.model.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductRequest(
        @Schema(
                description = "Nombre del producto",
                example = "Galletas",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 100,
                pattern = "[a-zA-Z0-9]"
        )
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @Schema(description = "Precio del producto", example = "2.50", requiredMode = Schema.RequiredMode.REQUIRED, maximum = "100000.00") @Positive(message = "El precio debe ser un valor positivo")
        Double price,

        @Schema(description = "Cantidad disponible del producto", example = "10", requiredMode = Schema.RequiredMode.REQUIRED, minimum = "0") @Min(value = 0, message = "La cantidad debe ser 0 o mayor")
        Integer quantity,

        @Schema(description = "Estado del producto", example = "ACTIVO", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"ACTIVO", "INACTIVO"}) @NotNull(message = "El estado es obligatorio")
        Status status
) {
}
