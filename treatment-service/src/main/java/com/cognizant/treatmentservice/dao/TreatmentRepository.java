package com.cognizant.treatmentservice.dao; // Note: Usually renamed to .repository for consistency

import com.cognizant.treatmentservice.entity.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TreatmentRepository extends JpaRepository<Treatment, Integer> {
    // Changed from findByPatientPatientID to findByPatientId
    List<Treatment> findByPatientId(Integer patientId);

    // You might also want to find treatments by Doctor
    List<Treatment> findByDoctorId(Integer doctorId);
}