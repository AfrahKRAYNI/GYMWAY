package fr.episen.gymway.subscription;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import fr.episen.gymway.subscription.model.Plan;
import fr.episen.gymway.subscription.model.ServiceType;
import fr.episen.gymway.subscription.model.Subscription;
import fr.episen.gymway.subscription.repository.PlanRepository;
import fr.episen.gymway.subscription.repository.SubscriptionRepository;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private static final UUID SALLE_DEMO = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID MEMBRE_DEMO = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Autowired
    private PlanRepository planRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Override
    public void run(String... args) {
        if (planRepository.count() > 0) {
            return;
        }

        Set<ServiceType> accesLibre = new HashSet<>();
        accesLibre.add(ServiceType.OPEN_ACCESS);
        planRepository.save(new Plan(SALLE_DEMO, "Acces libre", 2990, accesLibre));

        Set<ServiceType> premium = new HashSet<>();
        premium.add(ServiceType.OPEN_ACCESS);
        premium.add(ServiceType.CLASS);
        Plan formulePremium = planRepository.save(new Plan(SALLE_DEMO, "Premium", 4990, premium));

        Set<ServiceType> reeducation = new HashSet<>();
        reeducation.add(ServiceType.REHAB);
        reeducation.add(ServiceType.PHYSIO);
        planRepository.save(new Plan(SALLE_DEMO, "Reeducation", 5990, reeducation));

        LocalDate aujourdhui = LocalDate.now(ZoneId.of("Europe/Paris"));
        subscriptionRepository.save(new Subscription(MEMBRE_DEMO, SALLE_DEMO, formulePremium, aujourdhui, aujourdhui.plusMonths(1)));

        System.out.println("Formules et abonnement de demo crees");
    }
}