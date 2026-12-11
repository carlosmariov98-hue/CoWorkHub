package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.presentation.dto.catalog.MembershipPlanRequest;
import com.coworkhub.presentation.dto.catalog.MembershipPlanResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository, MemberRepository memberRepository) {
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public List<MembershipPlanResponse> findAll() {
        return planRepository.findAll().stream().map(MembershipPlanResponse::from).toList();
    }

    @Override
    public MembershipPlanResponse findById(Long id) {
        return MembershipPlanResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional
    public MembershipPlanResponse create(MembershipPlanRequest request) {
        String name = request.nombre().trim();
        if (planRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("RN-11", "Ya existe un plan llamado '" + name + "'");
        }
        MembershipPlan plan = new MembershipPlan();
        apply(plan, request, name);
        return MembershipPlanResponse.from(planRepository.save(plan));
    }

    @Override
    @Transactional
    public MembershipPlanResponse update(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = getOrThrow(id);
        String name = request.nombre().trim();
        if (planRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessRuleException("RN-11", "Ya existe un plan llamado '" + name + "'");
        }
        apply(plan, request, name);
        return MembershipPlanResponse.from(plan);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MembershipPlan plan = getOrThrow(id);
        if (memberRepository.existsByPlanId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar el plan porque tiene miembros asociados");
        }
        planRepository.delete(plan);
    }

    private MembershipPlan getOrThrow(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("plan", id));
    }

    private void apply(MembershipPlan p, MembershipPlanRequest r, String name) {
        p.setName(name);
        p.setIncludedHoursPerMonth(r.horasIncluidasMes());
        p.setOverageDiscount(r.descuentoExceso());
        p.setMaxActiveBookings(r.maxReservasActivas());
    }
}