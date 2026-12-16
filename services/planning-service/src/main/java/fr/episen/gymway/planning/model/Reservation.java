package fr.episen.gymway.planning.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"coursId", "userId"}))
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long coursId;
    private String userId;             
    private LocalDateTime dateReservation;

    public Reservation() {
    }

    public Reservation(Long coursId, String userId, LocalDateTime dateReservation) {
        this.coursId = coursId;
        this.userId = userId;
        this.dateReservation = dateReservation;
    }

  
    public Long getId() { return id; }
    public Long getCoursId() { return coursId; }
    public String getUserId() { return userId; }
}
