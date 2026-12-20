package fr.episen.gymway.planning.controller;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.planning.dto.SessionAvecPlaces;
import fr.episen.gymway.planning.model.Session;
import fr.episen.gymway.planning.repository.SessionRepository;

@RestController
public class SessionController {

    @Autowired
    private SessionRepository sessionRepository;

    @GetMapping("/sessions")
    public List<SessionAvecPlaces> listerSeances(@RequestParam UUID gymId) {
        Instant maintenant = Instant.now();
        Instant dansUneSemaine = maintenant.plus(7, ChronoUnit.DAYS);

        List<Session> seances = sessionRepository.findByGymIdAndStartAtBetweenOrderByStartAtAsc(gymId, maintenant, dansUneSemaine);

        List<SessionAvecPlaces> resultat = new ArrayList<>();
        for (Session seance : seances) {
            SessionAvecPlaces ligne = new SessionAvecPlaces();
            ligne.id = seance.getId();
            ligne.gymId = seance.getGymId();
            ligne.type = seance.getType();
            ligne.title = seance.getTitle();
            ligne.coachId = seance.getCoachId();
            ligne.startAt = seance.getStartAt();
            ligne.endAt = seance.getEndAt();
            ligne.capacity = seance.getCapacity();
            ligne.bookedCount = seance.getBookedCount();
            ligne.remainingPlaces = seance.getCapacity() - seance.getBookedCount();
            resultat.add(ligne);
        }
        return resultat;
    }
}