package fr.episen.gymway.subscription.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.episen.gymway.subscription.model.Subscription;
import fr.episen.gymway.subscription.model.SubscriptionStatus;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    List<Subscription> findByUserIdAndGymIdAndStatus(UUID userId, UUID gymId, SubscriptionStatus status);
}