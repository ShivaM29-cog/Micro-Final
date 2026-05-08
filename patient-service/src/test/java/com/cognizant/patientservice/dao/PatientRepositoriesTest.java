package com.cognizant.patientservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.patientservice.entity.Patient;
import com.cognizant.patientservice.entity.PatientDocument;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class PatientRepositoriesTest {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PatientDocumentRepository patientDocumentRepository;

    @Test
    void patientRepositoryFindsByUserIdAndContactInfo() {
        Patient patient = new Patient(null, 10, "Ravi", LocalDate.of(1990, 1, 1), "Male", "Street", "9999999999", "Pending");
        patientRepository.save(patient);

        assertThat(patientRepository.findByUserID(10)).isPresent();
        assertThat(patientRepository.findByContactInfo("9999999999")).hasSize(1);
        assertThat(patientRepository.findByUserID(999)).isEmpty();
    }

    @Test
    void documentRepositoryFindsByPatientId() {
        PatientDocument document = new PatientDocument();
        document.setPatientID(10);
        document.setDocType("IDProof");
        document.setFileURI("file://id.pdf");
        document.setVerificationStatus("Pending");
        patientDocumentRepository.save(document);

        assertThat(patientDocumentRepository.findByPatientID(10)).hasSize(1);
        assertThat(patientDocumentRepository.findByPatientID(999)).isEmpty();
    }
}
