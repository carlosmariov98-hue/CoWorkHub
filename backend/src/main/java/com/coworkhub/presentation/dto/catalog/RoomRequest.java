package com.coworkhub.presentation.dto.catalog;

import com.coworkhub.persistence.enums.RoomType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record RoomRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio (MEETING_ROOM, PRIVATE_OFFICE, DESK)")
        RoomType tipo,

        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor que 0")
        Integer capacidad,

        @NotNull(message = "La tarifa por hora es obligatoria")
        @Positive(message = "La tarifa por hora debe ser mayor que 0")
        @Digits(integer = 10, fraction = 2, message = "La tarifa admite máximo 2 decimales")
        BigDecimal tarifaHora,

        Boolean activa,          // opcional: si no se envía, queda en true

        @NotNull(message = "La sede es obligatoria")
        Long sedeId,

        Set<Long> equipamientoIds // opcional
) {}