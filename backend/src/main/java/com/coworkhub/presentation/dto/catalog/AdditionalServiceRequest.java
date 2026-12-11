package com.coworkhub.presentation.dto.catalog;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AdditionalServiceRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
        String nombre,

        @NotNull(message = "El precio unitario es obligatorio")
        @Positive(message = "El precio unitario debe ser mayor que 0")
        @Digits(integer = 10, fraction = 2, message = "El precio admite máximo 2 decimales")
        BigDecimal precioUnitario
) {}