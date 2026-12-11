package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.InvalidRequestException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.LocationService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.catalog.LocationRequest;
import com.coworkhub.presentation.dto.catalog.LocationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;

    // Inyección por constructor
    public LocationServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    public List<LocationResponse> findAll() {
        return locationRepository.findAll().stream().map(LocationResponse::from).toList();
    }

    @Override
    public LocationResponse findById(Long id) {
        return LocationResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional
    public LocationResponse create(LocationRequest request) {
        validateHours(request);
        Location location = new Location();
        apply(location, request);
        return LocationResponse.from(locationRepository.save(location));
    }

    @Override
    @Transactional
    public LocationResponse update(Long id, LocationRequest request) {
        validateHours(request);
        Location location = getOrThrow(id);
        apply(location, request);
        return LocationResponse.from(location); // entidad gestionada: se guarda al cerrar la transacción
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Location location = getOrThrow(id);
        if (roomRepository.existsByLocationId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar la sede porque tiene salas asociadas");
        }
        locationRepository.delete(location);
    }

    // ---------- auxiliares ----------
    private Location getOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("sede", id));
    }

    private void validateHours(LocationRequest r) {
        if (!r.horaCierre().isAfter(r.horaApertura())) {
            throw new InvalidRequestException("La hora de cierre debe ser posterior a la hora de apertura");
        }
    }

    private void apply(Location l, LocationRequest r) {
        l.setName(r.nombre().trim());
        l.setCity(r.ciudad().trim());
        l.setAddress(r.direccion().trim());
        l.setOpeningTime(r.horaApertura());
        l.setClosingTime(r.horaCierre());
    }
}