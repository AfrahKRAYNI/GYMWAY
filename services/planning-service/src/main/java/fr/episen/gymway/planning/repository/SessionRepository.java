package fr.episen.gymway.planning.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.episen.gymway.planning.model.Session;

public interface SessionRepository extends JpaRepository<Session, UUID> {

    
    List<Session> findByGymIdAndStartAtBetweenOrderByStartAtAsc(UUID gymId, Instant debut, Instant fin);

    boolean existsByStartAtAfter(Instant date);

   
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Session s SET s.bookedCount = s.bookedCount + 1 WHERE s.id = :id AND s.bookedCount < s.capacity")
    int prendreUnePlace(@Param("id") UUID id);
}