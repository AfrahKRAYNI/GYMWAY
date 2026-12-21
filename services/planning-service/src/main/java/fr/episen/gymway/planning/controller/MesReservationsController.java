package fr.episen.gymway.planning.controller;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.planning.model.Booking;
import fr.episen.gymway.planning.model.BookingStatus;
import fr.episen.gymway.planning.model.Session;
import fr.episen.gymway.planning.repository.BookingRepository;
import fr.episen.gymway.planning.repository.SessionRepository;

@RestController
public class MesReservationsController {

    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;

    public MesReservationsController(BookingRepository bookingRepository, SessionRepository sessionRepository) {
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
    }

    @GetMapping("/bookings")
    public List<Map<String, Object>> mesReservations(@RequestParam UUID userId) {
        Instant maintenant = Instant.now();
        List<Map<String, Object>> resultat = new ArrayList<>();

        for (Booking reservation : bookingRepository.findByUserIdAndStatus(userId, BookingStatus.CONFIRMED)) {
            Optional<Session> seanceTrouvee = sessionRepository.findById(reservation.getSessionId());
            if (seanceTrouvee.isPresent() && seanceTrouvee.get().getEndAt().isAfter(maintenant)) {
                Session seance = seanceTrouvee.get();
                Map<String, Object> ligne = new HashMap<>();
                ligne.put("bookingId", reservation.getId());
                ligne.put("sessionId", seance.getId());
                ligne.put("gymId", seance.getGymId());
                ligne.put("type", seance.getType());
                ligne.put("title", seance.getTitle());
                ligne.put("startAt", seance.getStartAt());
                ligne.put("endAt", seance.getEndAt());
                resultat.add(ligne);
            }
        }

        resultat.sort(Comparator.comparing(ligne -> (Instant) ligne.get("startAt")));
        return resultat;
    }
}
