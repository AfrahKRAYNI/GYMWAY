package fr.episen.gymway.planning.event;


public class ReservationCreatedEvent {

    public Long reservationId;
    public Long coursId;
    public Long coachId;
    public String userId;
    public String dateCours;   
}
