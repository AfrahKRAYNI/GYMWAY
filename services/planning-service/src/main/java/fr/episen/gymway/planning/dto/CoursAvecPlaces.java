package fr.episen.gymway.planning.dto;

import java.time.LocalDateTime;

public class CoursAvecPlaces {

    public Long id;
    public String titre;
    public Long salleId;
    public Long coachId;
    public LocalDateTime dateDebut;
    public int dureeMinutes;
    public int placesMax;
    public int placesRestantes;
}
