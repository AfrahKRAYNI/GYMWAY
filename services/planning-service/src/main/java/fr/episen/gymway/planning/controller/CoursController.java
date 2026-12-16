package fr.episen.gymway.planning.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.planning.dto.CoursAvecPlaces;
import fr.episen.gymway.planning.model.Cours;
import fr.episen.gymway.planning.repository.CoursRepository;
import fr.episen.gymway.planning.repository.ReservationRepository;

@RestController
public class CoursController {

    @Autowired
    private CoursRepository coursRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    
    @GetMapping("/cours")
    public List<CoursAvecPlaces> listerCours(@RequestParam Long salleId) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime dansUneSemaine = maintenant.plusDays(7);

        List<Cours> coursDeLaSemaine =
                coursRepository.findBySalleIdAndDateDebutBetweenOrderByDateDebutAsc(salleId, maintenant, dansUneSemaine);

        List<CoursAvecPlaces> resultat = new ArrayList<>();
        for (Cours cours : coursDeLaSemaine) {
            long nbInscrits = reservationRepository.countByCoursId(cours.getId());

            CoursAvecPlaces ligne = new CoursAvecPlaces();
            ligne.id = cours.getId();
            ligne.titre = cours.getTitre();
            ligne.salleId = cours.getSalleId();
            ligne.coachId = cours.getCoachId();
            ligne.dateDebut = cours.getDateDebut();
            ligne.dureeMinutes = cours.getDureeMinutes();
            ligne.placesMax = cours.getPlacesMax();
            ligne.placesRestantes = cours.getPlacesMax() - (int) nbInscrits;

            resultat.add(ligne);
        }
        return resultat;
    }
}
