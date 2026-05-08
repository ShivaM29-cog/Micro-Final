package com.cognizant.hospitalservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.hospitalservice.dao.HospitalRepository;
import com.cognizant.hospitalservice.dto.HospitalRequest;
import com.cognizant.hospitalservice.entity.Hospital;
import com.cognizant.hospitalservice.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HospitalServiceTest {

    @Mock
    private HospitalRepository hospitalRepository;

    @InjectMocks
    private HospitalService hospitalService;

    @Test
    void createSavesHospital() {
        when(hospitalRepository.save(any(Hospital.class))).thenReturn(new Hospital(1, "City Care", "Chennai", 100, "ACTIVE"));

        assertThat(hospitalService.create(request()).getName()).isEqualTo("City Care");
    }

    @Test
    void getByIdRejectsInvalidId() {
        assertThatThrownBy(() -> hospitalService.getById(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(hospitalRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hospitalService.getById(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void searchRequiresQuery() {
        assertThatThrownBy(() -> hospitalService.search(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Search query");
    }

    @Test
    void deleteRemovesExistingHospital() {
        when(hospitalRepository.existsById(1)).thenReturn(true);

        hospitalService.delete(1);

        verify(hospitalRepository).deleteById(1);
    }

    private HospitalRequest request() {
        HospitalRequest request = new HospitalRequest();
        request.setName("City Care");
        request.setLocation("Chennai");
        request.setCapacity(100);
        request.setStatus("ACTIVE");
        return request;
    }
}
