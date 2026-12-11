package com.coworkhub.presentation.dto.catalog;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MembershipPlanRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
        String nombre,

        @NotNull(message = "Las horas incluidas son obligatorias")
        @PositiveOrZero(message = "Las horas incluidas no pueden ser negativas")
        Integer horasIncluidasMes,

        @NotNull(message = "El descuento por exceso es obligatorio")
        @DecimalMin(value = "0.00", message = "El descuento mínimo es 0 %")
        @DecimalMax(value = "100.00", message = "El descuento máximo es 100 %")
        @Digits(integer = 3, fraction = 2, message = "El descuento admite máximo 2 decimales")
        BigDecimal descuentoExceso,

        @NotNull(message = "El máximo de reservas activas es obligatorio")
        @Positive(message = "El máximo de reservas activas debe ser mayor que 0")
        Integer maxReservasActivas
) {}