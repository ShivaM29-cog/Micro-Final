package com.cognizant.hospitalservice.service;

import com.cognizant.hospitalservice.dao.ResourceRepository;
import com.cognizant.hospitalservice.dto.ResourceRequest;
import com.cognizant.hospitalservice.dto.ResourceResponse;
import com.cognizant.hospitalservice.entity.Hospital;
import com.cognizant.hospitalservice.entity.Resource;
import com.cognizant.hospitalservice.exception.BadRequestException;
import com.cognizant.hospitalservice.exception.DuplicateResourceException;
import com.cognizant.hospitalservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceService {

    private static final Set<String> ALLOWED_RESOURCE_TYPES = Set.of("BEDS", "STAFFS", "EQUIPMENTS");

    private final ResourceRepository resourceRepository;
    private final HospitalService hospitalService;

    @Transactional
    public ResourceResponse add(ResourceRequest req) {
        log.info("Adding resource type={} to hospitalId={}", req.getType(), req.getHospitalID());

        validateAddRequest(req);
        String normalizedType = normalizeType(req.getType());

        Hospital hospital = hospitalService.findById(req.getHospitalID());
        if (resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCase(req.getHospitalID(), normalizedType)) {
            throw new DuplicateResourceException("Resource type '" + normalizedType + "' already exists for hospital id: " + req.getHospitalID() + ". Use update instead.");
        }

        Resource r = new Resource();
        r.setHospital(hospital);
        r.setType(normalizedType);
        r.setQuantity(req.getQuantity());
        r.setStatus(req.getStatus());

        Resource saved = resourceRepository.save(r);
        log.info("Resource created with ID: {}", saved.getResourceID());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> getAll(Integer hospitalId) {
        log.info("Fetching all resources{}", hospitalId != null ? " for hospital: " + hospitalId : "");

        List<Resource> list;
        if (hospitalId != null) {
            hospitalService.findById(hospitalId);
            list = resourceRepository.findByHospitalHospitalID(hospitalId);
        } else {
            list = resourceRepository.findAll();
        }

        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResourceResponse getById(Integer id) {
        log.info("Fetching resource with id: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Resource ID must be a positive number");
        }

        return toResponse(findById(id));
    }

    @Transactional
    public ResourceResponse update(Integer id, ResourceRequest req) {
        log.info("Updating resource with ID: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Resource ID must be a positive number");
        }
        validateAddRequest(req);

        Resource r = findById(id);
        Hospital hospital = hospitalService.findById(req.getHospitalID());
        String normalizedType = normalizeType(req.getType());

        if (resourceRepository.existsByHospitalHospitalIDAndTypeIgnoreCaseAndResourceIDNot(req.getHospitalID(), normalizedType, id)) {
            throw new DuplicateResourceException("Resource type '" + normalizedType + "' already exists for hospital id: " + req.getHospitalID() + ". Use a different type or update the existing resource.");
        }

        r.setHospital(hospital);
        r.setType(normalizedType);
        r.setQuantity(req.getQuantity());
        r.setStatus(req.getStatus());

        Resource updated = resourceRepository.save(r);
        log.info("Resource updated with ID: {}", updated.getResourceID());
        return toResponse(updated);
    }

    @Transactional
    public void delete(Integer id) {
        log.info("Deleting resource with ID: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Resource ID must be a positive number");
        }

        if (!resourceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resource not found with id: " + id);
        }

        resourceRepository.deleteById(id);
        log.info("Resource deleted successfully with ID: {}", id);
    }

    public long sumByType(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource type cannot be empty");
        }
        Long val = resourceRepository.sumQuantityByType(type);
        return val != null ? val : 0L;
    }

    private Resource findById(Integer id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }

    private ResourceResponse toResponse(Resource r) {
        return new ResourceResponse(r.getResourceID(),
                r.getHospital().getHospitalID(), r.getHospital().getName(),
                r.getType(), r.getQuantity(), r.getStatus());
    }

    private void validateAddRequest(ResourceRequest req) {
        if (req.getHospitalID() == null || req.getHospitalID() <= 0) {
            throw new IllegalArgumentException("Hospital ID must be a positive number");
        }
        if (req.getType() == null || req.getType().trim().isEmpty()) {
            throw new BadRequestException("Resource type is required and must be one of: beds, staffs, equipments");
        }
        if (!ALLOWED_RESOURCE_TYPES.contains(normalizeType(req.getType()))) {
            throw new BadRequestException("Resource type must be one of: beds, staffs, equipments");
        }
        if (req.getQuantity() == null || req.getQuantity() <= 0) {
            throw new IllegalArgumentException("Resource quantity must be greater than 0");
        }
    }

    private String normalizeType(String type) {
        return type == null ? null : type.trim().toUpperCase();
    }
}
