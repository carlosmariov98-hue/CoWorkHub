package com.coworkhub.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membership_plans")
@Getter
@Setter
@NoArgsConstructor
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80) // RN-11
    private String name;

    @Column(name = "included_hours_per_month", nullable = false)
    private Integer includedHoursPerMonth;

    // Porcentaje de descuento sobre las horas excedentes (ej. 20.00 = 20 %)
    @Column(name = "overage_discount", nullable = false, precision = 5, scale = 2)
    private BigDecimal overageDiscount;

    @Column(name = "max_active_bookings", nullable = false)
    private Integer maxActiveBookings;

    // 1 → N Member. Lado inverso: el dueño es Member (plan_id)
    @OneToMany(mappedBy = "plan", fetch = FetchType.LAZY)
    private List<Member> members = new ArrayList<>();
}