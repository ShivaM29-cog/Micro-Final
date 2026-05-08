package com.cognizant.appointmentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_CHECKED_IN = "CHECKED_IN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer appointmentid;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    @Builder.Default
    private String status = STATUS_PENDING;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private Integer doctorid;

    // CHANGED: Set to nullable = true to allow flexibility
    @Column(nullable = true)
    private Integer hospitalid;

    @Column(nullable = false)
    private Integer patientid;

    @Column(nullable = false)
    private Integer scheduleid;
}