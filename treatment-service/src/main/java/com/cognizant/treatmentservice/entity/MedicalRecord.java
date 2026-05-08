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
@Table(name = "medical_record")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer recordID;

    // NO FOREIGN KEY: We store the ID as a plain value
    // This makes the Treatment Service independent of the Patient DB schema
    @Column(name = "patient_id", nullable = false)
    private Integer patientId;

    @Column(name = "created_by_user_id")
    private Integer createdByUserId;

    @Column(columnDefinition = "TEXT")
    private String detailsJSON;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate date;

    private String status;
}