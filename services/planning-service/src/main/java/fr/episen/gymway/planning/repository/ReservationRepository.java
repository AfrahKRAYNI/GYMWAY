package fr.episen.gymway.planning.repository;

import fr.episen.gymway.planning.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    long countByCoursId(Long coursId);

    boolean existsByCoursIdAndUserId(Long coursId, String userId);

    List<Reservation> findByUserId(String userId);
}
