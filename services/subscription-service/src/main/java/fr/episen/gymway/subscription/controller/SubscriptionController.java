package fr.episen.gymway.subscription.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.subscription.dto.DemandeSubscription;
import fr.episen.gymway.subscription.model.Plan;
import fr.episen.gymway.subscription.model.ServiceType;
import fr.episen.gymway.subscription.model.Subscription;
import fr.episen.gymway.subscription.model.SubscriptionStatus;
import fr.episen.gymway.subscription.repository.PlanRepository;
import fr.episen.gymway.subscription.repository.SubscriptionRepository;

@RestController
public class SubscriptionController {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PlanRepository planRepository;

    @GetMapping("/subscriptions/active")
    public ResponseEntity<Map<String, Object>> abonnementActif(@RequestParam UUID userId, @RequestParam UUID gymId,
                                                               @RequestParam(required = false) ServiceType service) {
        Subscription abonnement = trouverAbonnementActif(userId, gymId);
        if (abonnement == null) {
            return erreur(HttpStatus.NOT_FOUND, "NO_ACTIVE_SUBSCRIPTION", "Aucun abonnement actif dans cette salle");
        }

        if (service != null && !abonnement.getPlan().getServices().contains(service)) {
            return erreur(HttpStatus.NOT_FOUND, "SERVICE_NOT_COVERED", "La formule ne couvre pas ce type de seance");
        }

        return ResponseEntity.ok(enReponse(abonnement));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<Map<String, Object>> souscrire(@RequestBody DemandeSubscription demande) {
        if (demande.userId == null || demande.gymId == null || demande.planId == null) {
            return erreur(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "userId, gymId et planId sont obligatoires");
        }

        Optional<Plan> formuleTrouvee = planRepository.findById(demande.planId);
        if (formuleTrouvee.isEmpty() || !formuleTrouvee.get().isActive()) {
            return erreur(HttpStatus.NOT_FOUND, "PLAN_NOT_FOUND", "Formule introuvable");
        }
        Plan formule = formuleTrouvee.get();

        if (!formule.getGymId().equals(demande.gymId)) {
            return erreur(HttpStatus.BAD_REQUEST, "PLAN_NOT_IN_GYM", "Cette formule n'est pas vendue dans cette salle");
        }

        if (trouverAbonnementActif(demande.userId, demande.gymId) != null) {
            return erreur(HttpStatus.CONFLICT, "ALREADY_SUBSCRIBED", "Vous avez deja un abonnement actif dans cette salle");
        }

        LocalDate debut = LocalDate.now(PARIS);
        LocalDate fin = debut.plusMonths(1);
        Subscription abonnement = subscriptionRepository.save(
                new Subscription(demande.userId, demande.gymId, formule, debut, fin));

        return ResponseEntity.status(HttpStatus.CREATED).body(enReponse(abonnement));
    }

    private Subscription trouverAbonnementActif(UUID userId, UUID gymId) {
        LocalDate aujourdhui = LocalDate.now(PARIS);
        List<Subscription> abonnements = subscriptionRepository.findByUserIdAndGymIdAndStatus(userId, gymId, SubscriptionStatus.ACTIVE);
        for (Subscription abonnement : abonnements) {
            boolean commence = !aujourdhui.isBefore(abonnement.getStartDate());
            boolean pasFini = !aujourdhui.isAfter(abonnement.getEndDate());
            if (commence && pasFini) {
                return abonnement;
            }
        }
        return null;
    }

    private Map<String, Object> enReponse(Subscription abonnement) {
        Map<String, Object> reponse = new HashMap<>();
        reponse.put("subscriptionId", abonnement.getId());
        reponse.put("userId", abonnement.getUserId());
        reponse.put("gymId", abonnement.getGymId());
        reponse.put("planId", abonnement.getPlan().getId());
        reponse.put("planName", abonnement.getPlan().getName());
        reponse.put("services", abonnement.getPlan().getServices());
        reponse.put("startDate", abonnement.getStartDate());
        reponse.put("endDate", abonnement.getEndDate());
        reponse.put("status", abonnement.getStatus());
        return reponse;
    }

    private ResponseEntity<Map<String, Object>> erreur(HttpStatus statut, String code, String message) {
        Map<String, Object> reponse = new HashMap<>();
        reponse.put("code", code);
        reponse.put("message", message);
        return ResponseEntity.status(statut).body(reponse);
    }
}