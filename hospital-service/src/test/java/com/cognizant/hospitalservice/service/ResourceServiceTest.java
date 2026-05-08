package com.cognizant.hospitalservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cognizant.hospitalservice.dao.ResourceRepository;
import com.cognizant.hospitalservice.dto.ResourceRequest;
import com.cognizant.hospitalservice.entity.Hospital;
import com.cognizant.hospitalservice.entity.Resource;
import com.cognizant.hospitalservice.exception.BadRequestException;
import com.cognizant.hospitalservice.exception.DuplicateResourceException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private HospitalService hospitalService;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    void addSavesResourceWhenTypeIsAllowed() {
        Hospital hospital = new Hospital(1, "City Care", "Chennai", 100, "ACTIVE");
        when(hospitalService.findById(1)).thenReturn(hospital);
        when(resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCase(1, "BEDS")).thenReturn(false);
        when(resourceRepository.save(any(Resource.class))).thenReturn(new Resource(2, hospital, "BEDS", 10, "AVAILABLE"));

        assertThat(resourceService.add(request()).getType()).isEqualTo("BEDS");
    }

    @Test
    void addRejectsUnsupportedType() {
        ResourceRequest request = request();
        request.setType("Medicine");

        assertThatThrownBy(() -> resourceService.add(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void addRejectsDuplicateResourceType() {
        when(hospitalService.findById(1)).thenReturn(new Hospital(1, "City Care", "Chennai", 100, "ACTIVE"));
        when(resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCase(1, "BEDS")).thenReturn(true);

        assertThatThrownBy(() -> resourceService.add(request()))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getByIdRejectsInvalidId() {
        assertThatThrownBy(() -> resourceService.getById(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sumByTypeReturnsZeroWhenRepositoryReturnsNull() {
        when(resourceRepository.sumQuantityByType("BEDS")).thenReturn(null);

        assertThat(resourceService.sumByType("BEDS")).isZero();
    }

    private ResourceRequest request() {
        ResourceRequest request = new ResourceRequest();
        request.setHospitalID(1);
        request.setType("beds");
        request.setQuantity(10);
        request.setStatus("AVAILABLE");
        return request;
    }
}
