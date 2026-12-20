package fr.episen.gymway.planning;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import fr.episen.gymway.planning.model.Session;
import fr.episen.gymway.planning.model.SessionType;
import fr.episen.gymway.planning.repository.SessionRepository;

@Component
public class DonneesDeDemo implements CommandLineRunner {

    public static final UUID SALLE_DEMO = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID COACH_1 = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID COACH_2 = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Autowired
    private SessionRepository sessionRepository;

    @Override
    public void run(String... args) {
        boolean ilResteDesSeances = sessionRepository.existsByStartAtAfter(Instant.now());
        if (ilResteDesSeances) {
            return;
        }

        LocalDate demain = LocalDate.now(PARIS).plusDays(1);
        LocalDate apresDemain = LocalDate.now(PARIS).plusDays(2);

        sessionRepository.save(new Session(SALLE_DEMO, SessionType.CLASS, "Pilates", COACH_1,
                aParis(demain, 10, 0), aParis(demain, 11, 0), 10));
        sessionRepository.save(new Session(SALLE_DEMO, SessionType.CLASS, "Renforcement musculaire", COACH_2,
                aParis(demain, 18, 0), aParis(demain, 19, 0), 12));
        sessionRepository.save(new Session(SALLE_DEMO, SessionType.CLASS, "Cardio", COACH_1,
                aParis(apresDemain, 12, 30), aParis(apresDemain, 13, 30), 2));
        sessionRepository.save(new Session(SALLE_DEMO, SessionType.OPEN_ACCESS, "Acces libre", null,
                aParis(apresDemain, 9, 0), aParis(apresDemain, 10, 0), 30));

        System.out.println("Seances de demo creees");
    }

    private Instant aParis(LocalDate jour, int heure, int minute) {
        return jour.atTime(heure, minute).atZone(PARIS).toInstant();
    }
}