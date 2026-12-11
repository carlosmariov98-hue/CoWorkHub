package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.AdditionalServiceService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingItemRepository;
import com.coworkhub.presentation.dto.catalog.AdditionalServiceRequest;
import com.coworkhub.presentation.dto.catalog.AdditionalServiceResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdditionalServiceServiceImpl implements AdditionalServiceService {

    private final AdditionalServiceRepository serviceRepository;
    private final BookingItemRepository bookingItemRepository;

    public AdditionalServiceServiceImpl(AdditionalServiceRepository serviceRepository,
                                        BookingItemRepository bookingItemRepository) {
        this.serviceRepository = serviceRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Override
    public List<AdditionalServiceResponse> findAll() {
        return serviceRepository.findAll().stream().map(AdditionalServiceResponse::from).toList();
    }

    @Override
    public AdditionalServiceResponse findById(Long id) {
        return AdditionalServiceResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional
    public AdditionalServiceResponse create(AdditionalServiceRequest request) {
        String name = request.nombre().trim();
        if (serviceRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("RN-11", "Ya existe un servicio llamado '" + name + "'");
        }
        AdditionalService service = new AdditionalService();
        service.setName(name);
        service.setUnitPrice(request.precioUnitario());
        return AdditionalServiceResponse.from(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public AdditionalServiceResponse update(Long id, AdditionalServiceRequest request) {
        AdditionalService service = getOrThrow(id);
        String name = request.nombre().trim();
        if (serviceRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessRuleException("RN-11", "Ya existe un servicio llamado '" + name + "'");
        }
        service.setName(name);
        // RN-07: el nuevo precio solo aplica a lo que se agregue desde ahora;
        // los booking_items ya guardados conservan su applied_unit_price
        service.setUnitPrice(request.precioUnitario());
        return AdditionalServiceResponse.from(service);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AdditionalService service = getOrThrow(id);
        if (bookingItemRepository.existsByServiceId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar el servicio porque ya se usó en reservas");
        }
        serviceRepository.delete(service);
    }

    private AdditionalService getOrThrow(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("servicio adicional", id));
    }
}