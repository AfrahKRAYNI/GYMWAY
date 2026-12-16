package fr.episen.gymway.planning.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;


@Entity
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;          
    private Long salleId;          
    private Long coachId;         
    private LocalDateTime dateDebut;
    private int dureeMinutes;      
    private int placesMax;

    public Cours() {
    }

    public Cours(String titre, Long salleId, Long coachId, LocalDateTime dateDebut, int dureeMinutes, int placesMax) {
        this.titre = titre;
        this.salleId = salleId;
        this.coachId = coachId;
        this.dateDebut = dateDebut;
        this.dureeMinutes = dureeMinutes;
        this.placesMax = placesMax;
    }

   
    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public Long getSalleId() { return salleId; }
    public Long getCoachId() { return coachId; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public int getDureeMinutes() { return dureeMinutes; }
    public int getPlacesMax() { return placesMax; }
}
