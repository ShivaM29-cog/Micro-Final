package com.cognizant.userservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Use lowercase 's' for the Java field
    @Column(name = "specialization")
    private String specialization;

    @OneToOne
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
}