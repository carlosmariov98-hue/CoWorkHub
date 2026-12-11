package com.coworkhub.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Parámetros de las reglas de negocio de reservas, leídos de application.properties.
 * Se validan al arrancar con @PostConstruct: si la configuración es incoherente, la app no inicia.
 */
@Getter
@Component
public class BookingPolicy {

    @Value("${coworkhub.booking.min-duration-minutes}")
    private int minDurationMinutes;

    @Value("${coworkhub.booking.max-duration-minutes}")
    private int maxDurationMinutes;

    @Value("${coworkhub.booking.slot-minutes}")
    private int slotMinutes;

    @Value("${coworkhub.booking.min-advance-hours}")
    private int minAdvanceHours;

    @Value("${coworkhub.cancellation.free-hours}")
    private int freeCancellationHours;

    @Value("${coworkhub.cancellation.late-hours}")
    private int lateCancellationHours;

    @Value("${coworkhub.cancellation.late-fee-percent}")
    private int lateCancellationFeePercent;

    @PostConstruct
    void validate() {
        if (minDurationMinutes <= 0 || maxDurationMinutes <= minDurationMinutes) {
            throw new IllegalStateException("Duración de reserva inválida: el mínimo debe ser mayor que 0 y menor que el máximo");
        }
        if (slotMinutes <= 0 || minDurationMinutes % slotMinutes != 0 || maxDurationMinutes % slotMinutes != 0) {
            throw new IllegalStateException("Las duraciones mínima y máxima deben ser múltiplos del bloque de " + slotMinutes + " min");
        }
        if (minAdvanceHours < 0) {
            throw new IllegalStateException("La anticipación mínima no puede ser negativa");
        }
        if (lateCancellationHours <= 0 || freeCancellationHours <= lateCancellationHours) {
            throw new IllegalStateException("Las horas de cancelación gratuita deben ser mayores que las de cancelación tardía");
        }
        if (lateCancellationFeePercent < 0 || lateCancellationFeePercent > 100) {
            throw new IllegalStateException("El porcentaje de cargo por cancelación debe estar entre 0 y 100");
        }
    }
}