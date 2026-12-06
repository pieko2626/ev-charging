package com.project.evcharging.reservation;

import com.project.evcharging.charger.Charger;
import jakarta.persistence.*;
import java.time.Instant;

@Entity 
@Table(name = "reservations")
public class Reservation {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charger_id", nullable = false)
    private Charger charger;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name= "end_time", nullable = false)
    private Instant endTime;

    public Reservation() {

    }

    public Reservation(Charger charger, Instant startTime, Instant endTime){
        this.charger = charger;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() {
        return id;
    }

    public Charger getCharger() {
        return charger;
    }

    public void setCharger(Charger charger) {
        this.charger = charger;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }
}
