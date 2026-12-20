package fr.episen.gymway.subscription.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.episen.gymway.subscription.model.Plan;

public interface PlanRepository extends JpaRepository<Plan, UUID> {

    List<Plan> findByGymIdAndActiveTrue(UUID gymId);
}