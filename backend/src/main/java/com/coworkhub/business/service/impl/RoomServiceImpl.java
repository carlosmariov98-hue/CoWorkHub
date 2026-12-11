package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.RoomService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.catalog.RoomRequest;
import com.coworkhub.presentation.dto.catalog.RoomResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final BookingRepository bookingRepository;

    public RoomServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
                           EquipmentRepository equipmentRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public List<RoomResponse> findAll(Long locationId) {
        List<Room> rooms = (locationId == null)
                ? roomRepository.findAll()
                : roomRepository.findByLocationId(locationId);
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @Override
    public RoomResponse findById(Long id) {
        return RoomResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional
    public RoomResponse create(RoomRequest request) {
        Location location = getLocation(request.sedeId());
        String name = request.nombre().trim();

        if (roomRepository.existsByLocationIdAndNameIgnoreCase(location.getId(), name)) {
            throw new BusinessRuleException("RN-11", "Ya existe una sala llamada '" + name + "' en esta sede");
        }

        Room room = new Room();
        apply(room, request, location, name);
        return RoomResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = getOrThrow(id);
        Location location = getLocation(request.sedeId());
        String name = request.nombre().trim();

        if (roomRepository.existsByLocationIdAndNameIgnoreCaseAndIdNot(location.getId(), name, id)) {
            throw new BusinessRuleException("RN-11", "Ya existe una sala llamada '" + name + "' en esta sede");
        }

        apply(room, request, location, name);
        return RoomResponse.from(room);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room room = getOrThrow(id);
        if (bookingRepository.existsByRoomId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar la sala porque tiene reservas registradas");
        }
        roomRepository.delete(room); // también borra sus filas de room_equipment (Room es el lado dueño)
    }

    // ---------- auxiliares ----------
    private Room getOrThrow(Long id) {
        return roomRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("sala", id));
    }

    private Location getLocation(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("sede", id));
    }

    private Set<Equipment> resolveEquipment(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Equipment> found = equipmentRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            Long missing = ids.stream()
                    .filter(id -> found.stream().noneMatch(e -> e.getId().equals(id)))
                    .findFirst().orElse(null);
            throw new ResourceNotFoundException("equipamiento", missing);
        }
        return new HashSet<>(found);
    }

    private void apply(Room room, RoomRequest r, Location location, String name) {
        room.setName(name);
        room.setType(r.tipo());
        room.setCapacity(r.capacidad());
        room.setHourlyRate(r.tarifaHora());
        room.setActive(r.activa() == null || r.activa());
        room.setLocation(location);
        room.setEquipment(resolveEquipment(r.equipamientoIds()));
    }
}