package com.cognizant.userservice.dao;

import com.cognizant.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User,Integer> {
    User findByEmail(String email);
    List<User> findByStatus(String status);
    // CHANGE THIS LINE:
    List<User> findByPhone(String phone);  // Was: User
}

