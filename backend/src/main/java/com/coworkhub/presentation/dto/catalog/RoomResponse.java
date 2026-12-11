package com.coworkhub.presentation.dto.catalog;

import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.enums.RoomType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record RoomResponse(
        Long id,
        String nombre,
        RoomType tipo,
        Integer capacidad,
        BigDecimal tarifaHora,
        Boolean activa,
        Long sedeId,
        String sedeNombre,
        List<EquipmentResponse> equipamientos
) {
    public static RoomResponse from(Room r) {
        List<EquipmentResponse> equipos = r.getEquipment().stream()
                .map(EquipmentResponse::from)
                .sorted(Comparator.comparing(EquipmentResponse::nombre))
                .toList();

        return new RoomResponse(r.getId(), r.getName(), r.getType(), r.getCapacity(),
                r.getHourlyRate(), r.getActive(),
                r.getLocation().getId(), r.getLocation().getName(), equipos);
    }
}