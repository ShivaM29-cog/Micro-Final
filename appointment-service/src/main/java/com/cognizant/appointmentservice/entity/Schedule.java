package com.cognizant.appointmentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // This acts as your Schedule ID

    @Column(nullable = false)
    private Integer doctorid;

    @Column(nullable = false)
    private LocalDate availableDate;

    @Column(nullable = false)
    private Integer startHour; // e.g., 9, 10, 11...

    @Column(nullable = false)
    private String status; // "AVAILABLE", "BOOKED"

    @Version
    private Long version; // Optimistic locking: Prevents concurrent updates
}