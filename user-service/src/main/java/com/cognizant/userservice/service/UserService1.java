package com.cognizant.userservice.service;

import com.cognizant.userservice.dao.DoctorRepository;
import com.cognizant.userservice.dao.UserRepository;
import com.cognizant.userservice.entity.User;
import com.cognizant.userservice.fiegnclient.PatientClient;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserService1 extends UserService{

    public UserService1(UserRepository userRepository, DoctorRepository doctorRepository, PatientClient patientClient, PasswordEncoder passwordEncoder)
    {
        super(userRepository,doctorRepository,patientClient,passwordEncoder);
    }

    @Override
    public User findUserByUsername(String email)
    {
        return  new User();
    }

}
