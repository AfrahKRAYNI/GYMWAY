package fr.episen.gymway.planning.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.episen.gymway.planning.model.Cours;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    
    List<Cours> findBySalleIdAndDateDebutBetweenOrderByDateDebutAsc(Long salleId, LocalDateTime debut, LocalDateTime fin);

  
    boolean existsByDateDebutAfter(LocalDateTime date);
}
