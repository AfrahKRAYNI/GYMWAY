package fr.episen.gymway.planning.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.planning.config.RabbitConfig;
import fr.episen.gymway.planning.dto.DemandeReservation;
import fr.episen.gymway.planning.event.ReservationCreatedEvent;
import fr.episen.gymway.planning.model.Cours;
import fr.episen.gymway.planning.model.Reservation;
import fr.episen.gymway.planning.repository.CoursRepository;
import fr.episen.gymway.planning.repository.ReservationRepository;

@RestController
public class ReservationController {

    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

    @Autowired
    private CoursRepository coursRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

   
    @Value("${gymway.events.exchange}")
    private String exchange;

   
    @PostMapping("/reservations")
    public ResponseEntity<Map<String, Object>> reserver(@RequestBody DemandeReservation demande) {
        Map<String, Object> reponse = new HashMap<>();

     
        if (demande.coursId == null || demande.userId == null || demande.userId.isBlank()) {
            reponse.put("erreur", "coursId et userId sont obligatoires");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
        }

       
        Optional<Cours> coursTrouve = coursRepository.findById(demande.coursId);
        if (coursTrouve.isEmpty()) {
            reponse.put("erreur", "Cours introuvable");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(reponse);
        }
        Cours cours = coursTrouve.get();

        
        LocalDateTime maintenant = LocalDateTime.now();
        if (cours.getDateDebut().isBefore(maintenant)) {
            reponse.put("erreur", "Ce cours a deja commence ou est termine");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
        }

        
        if (reservationRepository.existsByCoursIdAndUserId(demande.coursId, demande.userId)) {
            reponse.put("erreur", "Vous etes deja inscrit a ce cours");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(reponse);
        }

        
        long nbInscrits = reservationRepository.countByCoursId(demande.coursId);
        if (nbInscrits >= cours.getPlacesMax()) {
            reponse.put("erreur", "Le cours est complet");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(reponse);
        }

        
        Reservation reservation = new Reservation(demande.coursId, demande.userId, maintenant);
        reservation = reservationRepository.save(reservation);

        ReservationCreatedEvent evenement = new ReservationCreatedEvent();
        evenement.reservationId = reservation.getId();
        evenement.coursId = cours.getId();
        evenement.coachId = cours.getCoachId();
        evenement.userId = demande.userId;
        evenement.dateCours = cours.getDateDebut().toString();

        try {
            rabbitTemplate.convertAndSend(exchange, RabbitConfig.ROUTING_KEY_RESERVATION, evenement);
        } catch (AmqpException e) {
            log.error("Impossible de publier reservation.created pour la reservation {}", reservation.getId(), e);
        }

       
        reponse.put("message", "Inscription confirmee");
        reponse.put("reservationId", reservation.getId());
        reponse.put("coursId", cours.getId());
        reponse.put("titre", cours.getTitre());
        reponse.put("dateCours", cours.getDateDebut().toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    }

    
    @GetMapping("/reservations/en-cours")
    public Map<String, Object> reservationEnCours(@RequestParam String userId, @RequestParam Long salleId) {
        LocalDateTime maintenant = LocalDateTime.now();
        boolean trouve = false;

        List<Reservation> reservations = reservationRepository.findByUserId(userId);
        for (Reservation reservation : reservations) {
            Optional<Cours> coursTrouve = coursRepository.findById(reservation.getCoursId());
            if (coursTrouve.isPresent()) {
                Cours cours = coursTrouve.get();
                LocalDateTime ouverture = cours.getDateDebut().minusMinutes(15);
                LocalDateTime fin = cours.getDateDebut().plusMinutes(cours.getDureeMinutes());

                boolean bonneSalle = cours.getSalleId().equals(salleId);
                boolean bonCreneau = maintenant.isAfter(ouverture) && maintenant.isBefore(fin);
                if (bonneSalle && bonCreneau) {
                    trouve = true;
                    break;   
                }
            }
        }

        Map<String, Object> reponse = new HashMap<>();
        reponse.put("reservationEnCours", trouve);
        return reponse;
    }
}
