package fr.episen.gymway.planning.alert;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import fr.episen.gymway.planning.model.Session;

public interface SessionAlertRepository extends Repository<Session, UUID> {

    @Query("""
            SELECT s FROM Session s
            WHERE s.startAt > :now AND s.startAt <= :limit
              AND s.bookedCount = 0
              AND s.coachId IS NOT NULL
              AND s.emptyAlertSentAt IS NULL
            ORDER BY s.startAt""")
    List<Session> findEmptySessionsStartingBetween(@Param("now") Instant now, @Param("limit") Instant limit);

    // Ne marque la séance que si personne ne l'a fait avant : une seule alerte, même avec plusieurs instances.
    @Modifying
    @Query("""
            UPDATE Session s SET s.emptyAlertSentAt = :now
            WHERE s.id = :id AND s.emptyAlertSentAt IS NULL AND s.bookedCount = 0""")
    int markEmptyAlertSent(@Param("id") UUID id, @Param("now") Instant now);
}
