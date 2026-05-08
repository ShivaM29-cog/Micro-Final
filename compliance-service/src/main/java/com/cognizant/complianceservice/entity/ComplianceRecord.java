package com.cognizant.complianceservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "compliance_record")
public class ComplianceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer complianceID;

    // Cross-service polymorphic reference (No hard foreign key needed)
    @Column(nullable = false)
    private Integer entityId;

    @Column(nullable = false)
    private String type; // Appointment | Treatment | Hospital

    @Column(nullable = false)
    private String result; // Pass | Fail | Pending

    // Removed @CreationTimestamp and updatable=false
    // so this can act as a modifiable deadline date
    @Column(nullable = false)
    private LocalDate date;

    @Column(columnDefinition = "TEXT")
    private String notes;
}