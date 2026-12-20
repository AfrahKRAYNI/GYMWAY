package fr.episen.gymway.subscription.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gymway.subscription.model.Plan;
import fr.episen.gymway.subscription.repository.PlanRepository;

@RestController
public class PlanController {

    @Autowired
    private PlanRepository planRepository;

    @GetMapping("/plans")
    public List<Map<String, Object>> listerFormules(@RequestParam UUID gymId) {
        List<Plan> formules = planRepository.findByGymIdAndActiveTrue(gymId);
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Plan formule : formules) {
            Map<String, Object> ligne = new HashMap<>();
            ligne.put("id", formule.getId());
            ligne.put("gymId", formule.getGymId());
            ligne.put("name", formule.getName());
            ligne.put("priceCents", formule.getPriceCents());
            ligne.put("services", formule.getServices());
            resultat.add(ligne);
        }
        return resultat;
    }
}