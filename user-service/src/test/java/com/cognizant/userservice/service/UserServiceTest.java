package com.cognizant.userservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.userservice.dao.DoctorRepository;
import com.cognizant.userservice.dao.UserRepository;
import com.cognizant.userservice.dto.PatientRegisterRequest;
import com.cognizant.userservice.dto.PatientResponse;
import com.cognizant.userservice.dto.UserStatusRequest;
import com.cognizant.userservice.entity.Doctor;
import com.cognizant.userservice.entity.User;
import com.cognizant.userservice.exception.BadRequestException;
import com.cognizant.userservice.exception.ResourceNotFoundException;
import com.cognizant.userservice.fiegnclient.PatientClient;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PatientClient patientClient;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void findUserByUsernameThrowsWhenMissing() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(null);

        assertThatThrownBy(() -> userService.findUserByUsername("missing@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatusRejectsInvalidStatus() {
        UserStatusRequest request = new UserStatusRequest();
        request.setStatus("UNKNOWN");

        assertThatThrownBy(() -> userService.updateStatus(1, request, 99))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void updateStatusSyncsPatientStatus() {
        User user = user(1, "PATIENT");
        UserStatusRequest request = new UserStatusRequest();
        request.setStatus("APPROVED");
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        assertThat(userService.updateStatus(1, request, 99).getStatus()).isEqualTo("APPROVED");
        verify(patientClient).updateStatus(1, request, 99);
    }

    @Test
    void registerRejectsDuplicateEmailOrPhone() {
        when(userRepository.findByEmail("ravi@example.com")).thenReturn(user(1, "PATIENT"));

        assertThatThrownBy(() -> userService.register(registerRequest()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("This email/phone number already exists. Please try logging in instead.");
    }

    @Test
    void registerCreatesPatientUserAndDelegatesPatientCreation() {
        PatientRegisterRequest request = registerRequest();
        User saved = user(1, "PATIENT");
        PatientResponse patientResponse = new PatientResponse();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(null);
        when(userRepository.findByPhone(request.getContactInfo())).thenReturn(List.of());
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(patientClient.register(request, 1)).thenReturn(patientResponse);

        assertThat(userService.register(request)).isSameAs(patientResponse);
    }

    @Test
    void findDoctorsBySpecializationThrowsWhenNoneFound() {
        when(doctorRepository.findBySpecializationIgnoreCase("Cardiology")).thenReturn(List.of());

        assertThatThrownBy(() -> userService.findDoctorsBySpecialization("Cardiology"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findAllDoctorsMapsDoctorSearchDtos() {
        Doctor doctor = new Doctor();
        doctor.setUser(user(10, "DOCTOR"));
        doctor.setSpecialization("Cardiology");
        when(doctorRepository.findAll()).thenReturn(List.of(doctor));

        assertThat(userService.findAllDoctors()).hasSize(1);
    }

    private PatientRegisterRequest registerRequest() {
        PatientRegisterRequest request = new PatientRegisterRequest();
        request.setName("Ravi");
        request.setDob("1990-01-01");
        request.setGender("Male");
        request.setAddress("Street");
        request.setContactInfo("9999999999");
        request.setEmail("ravi@example.com");
        request.setPassword("password");
        return request;
    }

    private User user(Integer id, String role) {
        User user = new User();
        user.setUserID(id);
        user.setName("Ravi");
        user.setRole(role);
        user.setEmail("ravi@example.com");
        user.setPhone("9999999999");
        user.setStatus("PENDING");
        return user;
    }
}
