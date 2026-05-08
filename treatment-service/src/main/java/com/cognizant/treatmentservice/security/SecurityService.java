package com.cognizant.treatmentservice.security;

import org.springframework.data.repository.query.Param;
import com.cognizant.treatmentservice.client.PatientClient;
import com.cognizant.treatmentservice.dto.PatientDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("securityService")
@RequiredArgsConstructor
public class SecurityService {

    private final PatientClient patientClient;

    public boolean isIdOwner(@Param("patientId") Integer patientId) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        System.out.println(">>> DEBUG STEP 1: Logged-in User Email: [" + currentUserEmail + "]");

        try {
            PatientDTO patient = patientClient.getPatientById(patientId);

            if (patient == null) {
                System.out.println(">>> DEBUG STEP 2: Patient not found in DB for ID: " + patientId);
                return false;
            }

            System.out.println(">>> DEBUG STEP 3: DB Patient Email: [" + patient.getEmail() + "]");

            boolean match = patient.getEmail() != null && patient.getEmail().equalsIgnoreCase(currentUserEmail);
            System.out.println(">>> DEBUG STEP 4: Do they match? " + match);

            return match;
        } catch (Exception e) {
            System.out.println(">>> DEBUG ERROR: Feign call failed! Error: " + e.getMessage());
            e.printStackTrace(); // This is important to see the full error
            return false;
        }
    }
}