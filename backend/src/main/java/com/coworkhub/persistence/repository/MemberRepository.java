package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // RN-12: no borrar un plan que tiene miembros
    boolean existsByPlanId(Long planId);
}