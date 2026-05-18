package com.cognizant.userservice.dao;

import com.cognizant.userservice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

    List<Doctor> findBySpecializationIgnoreCase(String specialization);
}
