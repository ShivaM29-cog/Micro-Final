package com.cognizant.reportingservice.dao;

import com.cognizant.reportingservice.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {

    List<Report> findByType(String type);

    List<Report> findAllByOrderByGeneratedAtDesc();
}
