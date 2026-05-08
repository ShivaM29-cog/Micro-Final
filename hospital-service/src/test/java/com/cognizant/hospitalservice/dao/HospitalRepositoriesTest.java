package com.cognizant.hospitalservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.hospitalservice.entity.Hospital;
import com.cognizant.hospitalservice.entity.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class HospitalRepositoriesTest {

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Test
    void searchFindsHospitalByNameOrLocation() {
        Hospital hospital = new Hospital(null, "City Care", "Chennai", 100, "ACTIVE");
        hospitalRepository.save(hospital);

        assertThat(hospitalRepository.search("city")).hasSize(1);
        assertThat(hospitalRepository.search("chennai")).hasSize(1);
        assertThat(hospitalRepository.search("missing")).isEmpty();
    }

    @Test
    void resourceQueriesFindByHospitalAndType() {
        Hospital hospital = hospitalRepository.save(new Hospital(null, "City Care", "Chennai", 100, "ACTIVE"));
        resourceRepository.save(new Resource(null, hospital, "Beds", 12, "AVAILABLE"));

        assertThat(resourceRepository.findByHospitalHospitalID(hospital.getHospitalID())).hasSize(1);
        assertThat(resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCase(hospital.getHospitalID(), "beds")).isTrue();
        assertThat(resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCaseAndResourceIDNot(hospital.getHospitalID(), "beds", -1)).isTrue();
        assertThat(resourceRepository.sumQuantityByType("Beds")).isEqualTo(12);
        assertThat(resourceRepository.findByHospitalHospitalID(999)).isEmpty();
    }
}
