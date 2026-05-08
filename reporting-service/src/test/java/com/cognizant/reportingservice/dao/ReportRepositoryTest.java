package com.cognizant.reportingservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.reportingservice.entity.Report;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void findsReportsByTypeAndOrdersByGeneratedAtDescending() {
        Report summary = new Report();
        summary.setTitle("Summary");
        summary.setType("SUMMARY");
        summary.setGeneratedBy(1);
        summary.setData("{}");
        reportRepository.save(summary);

        assertThat(reportRepository.findByType("SUMMARY")).hasSize(1);
        assertThat(reportRepository.findByType("MISSING")).isEmpty();
        assertThat(reportRepository.findAllByOrderByGeneratedAtDesc()).hasSize(1);
    }
}
