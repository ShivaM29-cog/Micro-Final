package com.cognizant.patientservice.dao;

import com.cognizant.patientservice.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Integer> {
    Optional<Patient> findByUserID(Integer userID);
    // CHANGE THIS LINE:
    List<Patient> findByContactInfo(String contactInfo);  // Was: Optional<Patient>
}
