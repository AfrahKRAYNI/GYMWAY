package fr.episen.gymway.planning.controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.planning.dto.DemandeBooking;
import fr.episen.gymway.planning.event.BookingCreated;
import fr.episen.gymway.planning.model.Booking;
import fr.episen.gymway.planning.model.BookingStatus;
import fr.episen.gymway.planning.model.Session;
import fr.episen.gymway.planning.repository.BookingRepository;
import fr.episen.gymway.planning.repository.SessionRepository;

@RestController
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
private ApplicationEventPublisher events;

    @PostMapping("/bookings")
    @Transactional
    public ResponseEntity<Map<String, Object>> reserver(@RequestBody DemandeBooking demande) {
        if (demande.sessionId == null || demande.userId == null) {
            return erreur(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "sessionId et userId sont obligatoires");
        }

        Optional<Session> seanceTrouvee = sessionRepository.findById(demande.sessionId);
        if (seanceTrouvee.isEmpty()) {
            return erreur(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Seance introuvable");
        }
        Session seance = seanceTrouvee.get();

        if (seance.getStartAt().isBefore(Instant.now())) {
            return erreur(HttpStatus.BAD_REQUEST, "SESSION_ALREADY_STARTED", "Cette seance a deja commence");
        }

        boolean dejaInscrit = bookingRepository.existsBySessionIdAndUserIdAndStatus(demande.sessionId, demande.userId, BookingStatus.CONFIRMED);
        if (dejaInscrit) {
            return erreur(HttpStatus.CONFLICT, "ALREADY_BOOKED", "Vous etes deja inscrit a cette seance");
        }

        int lignesModifiees = sessionRepository.prendreUnePlace(demande.sessionId);
        if (lignesModifiees == 0) {
            return erreur(HttpStatus.CONFLICT, "SESSION_FULL", "La seance est complete");
        }

        Booking reservation = bookingRepository.save(new Booking(demande.sessionId, demande.userId));
        Session seanceAJour = sessionRepository.findById(demande.sessionId).get();

        events.publishEvent(new BookingCreated(
        UUID.randomUUID(),            // eventId
        BookingCreated.TYPE,          // type = "booking.created"
        Instant.now(),                // occurredAt
        reservation.getId(),          // bookingId
        seanceAJour.getId(),          // sessionId
        seanceAJour.getGymId(),       // gymId
        demande.userId,               // userId
        seanceAJour.getCoachId(),     // coachId
        seanceAJour.getTitle(),       // title
        seanceAJour.getStartAt(),     // start
        seanceAJour.getBookedCount(), // bookedCount
        seanceAJour.getCapacity()));  // capacity

        Map<String, Object> reponse = new HashMap<>();
        reponse.put("bookingId", reservation.getId());
        reponse.put("sessionId", seanceAJour.getId());
        reponse.put("title", seanceAJour.getTitle());
        reponse.put("startAt", seanceAJour.getStartAt());
        reponse.put("bookedCount", seanceAJour.getBookedCount());
        reponse.put("status", reservation.getStatus());
        return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    }

        @GetMapping("/bookings/current")
    public ResponseEntity<Void> reservationEnCours(@RequestParam UUID userId, @RequestParam UUID gymId,
                                                   @RequestParam(required = false) Instant at) {
        Instant moment = at;
        if (moment == null) {
            moment = Instant.now();
        }

        List<Booking> reservations = bookingRepository.findByUserIdAndStatus(userId, BookingStatus.CONFIRMED);
        for (Booking reservation : reservations) {
            Optional<Session> seanceTrouvee = sessionRepository.findById(reservation.getSessionId());
            if (seanceTrouvee.isPresent()) {
                Session seance = seanceTrouvee.get();
                Instant ouverture = seance.getStartAt().minusSeconds(15 * 60);

                boolean bonneSalle = seance.getGymId().equals(gymId);
                boolean bonCreneau = moment.isAfter(ouverture) && moment.isBefore(seance.getEndAt());
                if (bonneSalle && bonCreneau) {
                    return ResponseEntity.ok().build();
                }
            }
        }
        return ResponseEntity.notFound().build();
    }

    private ResponseEntity<Map<String, Object>> erreur(HttpStatus statut, String code, String message) {
        Map<String, Object> reponse = new HashMap<>();
        reponse.put("code", code);
        reponse.put("message", message);
        return ResponseEntity.status(statut).body(reponse);
    }
}