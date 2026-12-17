package fr.episen.gymway.access.repository;

import fr.episen.gymway.access.domain.Passage;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PassageRepository extends JpaRepository<Passage, UUID> {

    Optional<Passage> findByScanId(UUID scanId);

    List<Passage> findTop20ByOrderByAtDesc();

    List<Passage> findTop20ByUserIdOrderByAtDesc(UUID userId);
}