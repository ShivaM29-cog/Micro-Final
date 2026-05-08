package com.cognizant.treatmentservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.treatmentservice.entity.MedicalRecord;
import com.cognizant.treatmentservice.entity.Treatment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class TreatmentRepositoriesTest {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Test
    void treatmentRepositoryFindsByPatientAndDoctor() {
        Treatment treatment = new Treatment();
        treatment.setPatientId(10);
        treatment.setDoctorId(20);
        treatment.setDiagnosis("Cold");
        treatment.setPrescription("Rest");
        treatment.setStatus("Active");
        treatmentRepository.save(treatment);

        assertThat(treatmentRepository.findByPatientId(10)).hasSize(1);
        assertThat(treatmentRepository.findByDoctorId(20)).hasSize(1);
        assertThat(treatmentRepository.findByPatientId(999)).isEmpty();
    }

    @Test
    void medicalRecordRepositoryFindsByPatientId() {
        MedicalRecord record = new MedicalRecord();
        record.setPatientId(10);
        record.setCreatedByUserId(20);
        record.setDetailsJSON("{}");
        record.setStatus("Active");
        medicalRecordRepository.save(record);

        assertThat(medicalRecordRepository.findByPatientId(10)).isPresent();
        assertThat(medicalRecordRepository.findByPatientId(999)).isEmpty();
    }
}
