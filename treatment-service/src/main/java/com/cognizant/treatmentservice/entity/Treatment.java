package com.cognizant.treatmentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "treatment")
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer treatmentID;

    // We store only the ID. No @ManyToOne relationship.
    @Column(name = "patient_id", nullable = false)
    private Integer patientId;

    // We store only the ID of the doctor (who is a User)
    @Column(name = "doctor_id", nullable = false)
    private Integer doctorId;

    @Column(nullable = false)
    private String diagnosis;

    @Column(nullable = false)
    private String prescription;

    @Column(columnDefinition = "TEXT")
    private String treatmentNotes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String status;
}