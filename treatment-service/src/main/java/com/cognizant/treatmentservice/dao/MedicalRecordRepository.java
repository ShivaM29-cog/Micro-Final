package com.cognizant.treatmentservice.dao;

import com.cognizant.treatmentservice.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Integer> {

    // Use List because a patient usually has many records
    //List<MedicalRecord> findByPatientId(Integer patientId);

    // Alternative: If you only want the single latest record
    //Optional<MedicalRecord> findFirstByPatientIdOrderByDateDesc(Integer patientId);
    Optional<MedicalRecord> findByPatientId(Integer patientID);
}