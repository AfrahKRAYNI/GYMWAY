package fr.episen.gymway.planning.dto;

import java.time.Instant;
import java.util.UUID;

import fr.episen.gymway.planning.model.SessionType;

public class SessionAvecPlaces {

    public UUID id;
    public UUID gymId;
    public SessionType type;
    public String title;
    public UUID coachId;
    public Instant startAt;
    public Instant endAt;
    public int capacity;
    public int bookedCount;
    public int remainingPlaces;
}