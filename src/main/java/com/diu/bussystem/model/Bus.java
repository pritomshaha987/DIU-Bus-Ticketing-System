package com.diu.bussystem.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;



@Entity
@Data
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String busName;
    private String fromLocation;
    private String toLocation;
    private LocalDate journeyDate;
    private LocalTime journeyTime;
    private String routeName;
    private int totalSeats;  // Total seats in the bus
    private int bookedSeats; // Number of booked seats
    private int fare;
    private boolean active = true;

    private int availableSeats;

    // Method to calculate available seats
    @PrePersist
    @PreUpdate
    public void updateAvailableSeats() {
        this.availableSeats = totalSeats - bookedSeats;  // Calculate available seats
    }
}

