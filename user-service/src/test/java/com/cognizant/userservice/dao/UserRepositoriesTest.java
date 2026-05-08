package com.cognizant.userservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.userservice.entity.Doctor;
import com.cognizant.userservice.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:userrepo;MODE=MySQL;NON_KEYWORDS=USER",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoriesTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Test
    void userRepositoryFindsByEmailStatusAndPhone() {
        User user = new User(null, "Meera", "PATIENT", "meera@example.com", "9999999999", "PENDING", "secret", "Street", "9999999999");
        userRepository.save(user);

        assertThat(userRepository.findByEmail("meera@example.com")).isNotNull();
        assertThat(userRepository.findByStatus("PENDING")).hasSize(1);
        assertThat(userRepository.findByPhone("9999999999")).hasSize(1);
        assertThat(userRepository.findByEmail("missing@example.com")).isNull();
    }

    @Test
    void doctorRepositoryFindsBySpecializationIgnoringCase() {
        User user = userRepository.save(new User(null, "Arun", "DOCTOR", "arun@example.com", "8888888888", "APPROVED", "secret", "Street", "8888888888"));
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization("Cardiologist");
        doctorRepository.save(doctor);

        assertThat(doctorRepository.findBySpecializationIgnoreCase("cardiologist")).hasSize(1);
        assertThat(doctorRepository.findBySpecializationIgnoreCase("neurology")).isEmpty();
    }
}
