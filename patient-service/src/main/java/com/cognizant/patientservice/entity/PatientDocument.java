package com.cognizant.patientservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "patient_document")
public class PatientDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer documentID;

    private Integer patientID; // Simple field, no Foreign Key constraint
    private String docType;
    @Column(columnDefinition = "LONGTEXT")
    private String fileURI;

    @CreationTimestamp
    private LocalDateTime uploadedDate;
    private String verificationStatus;
}