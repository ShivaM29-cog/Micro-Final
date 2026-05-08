//package com.cognizant.healthCare.dao;
//
//import com.cognizant.treatmentservice.dao.MedicalRecordRepository;
//import com.cognizant.treatmentservice.dao.TreatmentRepository;
//import com.cognizant.treatmentservice.entity.MedicalRecord;
//import com.cognizant.treatmentservice.entity.Treatment;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@DataJpaTest
//class RepositoryTests {
//
//    @Autowired
//    private TreatmentRepository treatmentRepository;
//
//    @Autowired
//    private MedicalRecordRepository medicalRecordRepository;
//
//    @Test
//    void testSaveAndFindTreatmentByPatientId() {
//        Treatment treatment = new Treatment();
//        treatment.setPatientId(1);
//        treatment.setDoctorId(2);
//        treatment.setDiagnosis("Cold");
//        treatment.setPrescription("Rest");
//        treatment.setTreatmentNotes("Drink fluids");
//        treatment.setStatus("Ongoing");
//
//        Treatment saved = treatmentRepository.save(treatment);
//
//        assertNotNull(saved.getTreatmentID());
//        assertEquals("Cold", saved.getDiagnosis());
//
//        List<Treatment> treatments = treatmentRepository.findByPatientId(1);
//        assertEquals(1, treatments.size());
//        assertEquals("Cold", treatments.get(0).getDiagnosis());
//    }
//
//    @Test
//    void testFindTreatmentByDoctorId() {
//        Treatment treatment = new Treatment();
//        treatment.setPatientId(1);
//        treatment.setDoctorId(99);
//        treatment.setDiagnosis("Flu");
//        treatment.setPrescription("Medication");
//        treatment.setTreatmentNotes("Rest well");
//        treatment.setStatus("Recovered");
//
//        treatmentRepository.save(treatment);
//
//        List<Treatment> treatments = treatmentRepository.findByDoctorId(99);
//        assertEquals(1, treatments.size());
//        assertEquals("Flu", treatments.get(0).getDiagnosis());
//    }
//
//    @Test
//    void testSaveAndFindMedicalRecordByPatientId() {
//        MedicalRecord record = new MedicalRecord();
//        record.setPatientId(1);
//        record.setCreatedByUserId(2);
//        record.setDetailsJSON("{\"diagnosis\":\"Flu\"}");
//        record.setStatus("Recovered");
//
//        MedicalRecord saved = medicalRecordRepository.save(record);
//
//        assertNotNull(saved.getRecordID());
//        assertEquals("Recovered", saved.getStatus());
//
//        Optional<MedicalRecord> found = medicalRecordRepository.findByPatientId(1);
//        assertTrue(found.isPresent());
//        assertEquals("Recovered", found.get().getStatus());
//        assertEquals("{\"diagnosis\":\"Flu\"}", found.get().getDetailsJSON());
//    }
//}
