package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    // RN-12 / S-18: no borrar una sala que tiene reservas
    boolean existsByRoomId(Long roomId);
}