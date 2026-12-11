package com.coworkhub.presentation.dto.catalog;

import com.coworkhub.persistence.entity.MembershipPlan;

import java.math.BigDecimal;

public record MembershipPlanResponse(
        Long id,
        String nombre,
        Integer horasIncluidasMes,
        BigDecimal descuentoExceso,
        Integer maxReservasActivas
) {
    public static MembershipPlanResponse from(MembershipPlan p) {
        return new MembershipPlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(),
                p.getOverageDiscount(), p.getMaxActiveBookings());
    }
}