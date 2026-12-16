package fr.episen.gymway.planning;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import fr.episen.gymway.planning.model.Cours;
import fr.episen.gymway.planning.repository.CoursRepository;


@Component
public class DonneesDeDemo implements CommandLineRunner {

    @Autowired
    private CoursRepository coursRepository;

    @Override
    public void run(String... args) {
        boolean ilResteDesCours = coursRepository.existsByDateDebutAfter(LocalDateTime.now());
        if (ilResteDesCours) {
            return;
        }

        LocalDate demain = LocalDate.now().plusDays(1);
        LocalDate apresDemain = LocalDate.now().plusDays(2);

       
        coursRepository.save(new Cours("Pilates", 1L, 1L, LocalDateTime.of(demain, LocalTime.of(10, 0)), 60, 10));
        coursRepository.save(new Cours("Renforcement musculaire", 1L, 2L, LocalDateTime.of(demain, LocalTime.of(18, 0)), 60, 12));
        coursRepository.save(new Cours("Cardio", 1L, 1L, LocalDateTime.of(apresDemain, LocalTime.of(12, 30)), 60, 2));
      
        coursRepository.save(new Cours("Yoga", 2L, 3L, LocalDateTime.of(apresDemain, LocalTime.of(19, 0)), 60, 15));

        System.out.println("Cours de demo crees");
    }
}
