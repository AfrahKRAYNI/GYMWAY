package fr.episen.gymway.planning.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.episen.gymway.planning.model.Booking;
import fr.episen.gymway.planning.model.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    boolean existsBySessionIdAndUserIdAndStatus(UUID sessionId, UUID userId, BookingStatus status);

    List<Booking> findByUserIdAndStatus(UUID userId, BookingStatus status);
}