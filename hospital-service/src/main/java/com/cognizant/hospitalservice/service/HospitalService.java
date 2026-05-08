package com.cognizant.hospitalservice.service;

import com.cognizant.hospitalservice.dao.HospitalRepository;
import com.cognizant.hospitalservice.dto.HospitalRequest;
import com.cognizant.hospitalservice.dto.HospitalResponse;
import com.cognizant.hospitalservice.entity.Hospital;
import com.cognizant.hospitalservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    @Transactional
    public HospitalResponse create(HospitalRequest req) {
        log.info("Creating hospital: {}", req.getName());

        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Hospital name cannot be empty");
        }
        if (req.getCapacity() == null || req.getCapacity() <= 0) {
            throw new IllegalArgumentException("Hospital capacity must be greater than 0");
        }

        Hospital h = new Hospital();
        h.setName(req.getName());
        h.setLocation(req.getLocation());
        h.setCapacity(req.getCapacity());
        h.setStatus(req.getStatus());

        Hospital saved = hospitalRepository.save(h);
        log.info("Hospital created with ID: {}", saved.getHospitalID());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<HospitalResponse> getAll() {
        log.info("Fetching all hospitals");
        List<Hospital> hospitals = hospitalRepository.findAll();

        return hospitals.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HospitalResponse getById(Integer id) {
        log.info("Fetching hospital with id: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Hospital ID must be a positive number");
        }

        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public List<HospitalResponse> search(String query) {
        log.info("Searching hospitals with query: {}", query);

        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }

        List<Hospital> results = hospitalRepository.search(query);

        return results.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public HospitalResponse update(Integer id, HospitalRequest req) {
        log.info("Updating hospital with ID: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Hospital ID must be a positive number");
        }
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Hospital name cannot be empty");
        }
        if (req.getCapacity() == null || req.getCapacity() <= 0) {
            throw new IllegalArgumentException("Hospital capacity must be greater than 0");
        }

        Hospital h = findById(id);
        h.setName(req.getName());
        h.setLocation(req.getLocation());
        h.setCapacity(req.getCapacity());
        h.setStatus(req.getStatus());

        Hospital updated = hospitalRepository.save(h);
        log.info("Hospital updated with ID: {}", updated.getHospitalID());
        return toResponse(updated);
    }

    @Transactional
    public void delete(Integer id) {
        log.info("Deleting hospital with ID: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Hospital ID must be a positive number");
        }

        if (!hospitalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hospital not found with id: " + id);
        }

        hospitalRepository.deleteById(id);
        log.info("Hospital deleted successfully with ID: {}", id);
    }

    public Hospital findById(Integer id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with id: " + id));
    }

    private HospitalResponse toResponse(Hospital h) {
        return new HospitalResponse(h.getHospitalID(), h.getName(), h.getLocation(),
                h.getCapacity(), h.getStatus());
    }
}
