package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Room;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    // @EntityGraph trae sede y equipos en la MISMA consulta → evita N+1
    @Override
    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findAll();

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocationId(Long locationId);

    @EntityGraph(attributePaths = {"location", "equipment"})
    Optional<Room> findWithDetailsById(Long id);

    // RN-11: nombre único dentro de la sede
    boolean existsByLocationIdAndNameIgnoreCase(Long locationId, String name);
    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);

    // RN-12: no borrar lo que está en uso
    boolean existsByLocationId(Long locationId);
    boolean existsByEquipment_Id(Long equipmentId);
}