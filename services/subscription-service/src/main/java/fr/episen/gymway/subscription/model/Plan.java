package fr.episen.gymway.subscription.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.Check;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "plan")
@Check(constraints = "price_cents >= 0")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gym_id", nullable = false)
    private UUID gymId;

    @Column(nullable = false)
    private String name;

    @Column(name = "price_cents", nullable = false)
    private int priceCents;

    @Column(nullable = false)
    private boolean active = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "plan_service", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "service", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<ServiceType> services = new HashSet<>();

    protected Plan() {
    }

    public Plan(UUID gymId, String name, int priceCents, Set<ServiceType> services) {
        this.gymId = gymId;
        this.name = name;
        this.priceCents = priceCents;
        this.services = services;
    }

    public UUID getId() { return id; }
    public UUID getGymId() { return gymId; }
    public String getName() { return name; }
    public int getPriceCents() { return priceCents; }
    public boolean isActive() { return active; }
    public Set<ServiceType> getServices() { return services; }
}