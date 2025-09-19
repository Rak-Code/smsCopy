package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.entity.School;
import com.laitusneo.eschool.repository.SchoolRepository;
import com.laitusneo.eschool.service.SchoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SchoolServiceImpl implements SchoolService {

    @Autowired
    private SchoolRepository schoolRepository;

    @Override
    public School createSchool(School school) {
        // Validate required fields
        if (school.getSchoolCode() == null || school.getSchoolCode().trim().isEmpty()) {
            throw new RuntimeException("School code is required and cannot be empty");
        }
        
        if (school.getName() == null || school.getName().trim().isEmpty()) {
            throw new RuntimeException("School name is required and cannot be empty");
        }
        
        if (school.getSchoolType() == null) {
            throw new RuntimeException("School type is required. Valid values: PUBLIC, PRIVATE, INTERNATIONAL, CHARTER");
        }

        // Validate unique constraints
        if (schoolRepository.existsBySchoolCode(school.getSchoolCode())) {
            throw new RuntimeException("School code already exists: " + school.getSchoolCode());
        }

        if (school.getRegistrationNumber() != null && !school.getRegistrationNumber().trim().isEmpty() &&
            schoolRepository.existsByRegistrationNumber(school.getRegistrationNumber())) {
            throw new RuntimeException("Registration number already exists: " + school.getRegistrationNumber());
        }

        // Set default values if not provided
        if (school.getStatus() == null) {
            school.setStatus(School.Status.ACTIVE);
        }

        if (school.getOnboardingCompleted() == null) {
            school.setOnboardingCompleted(false);
        }
        
        if (school.getCountry() == null || school.getCountry().trim().isEmpty()) {
            school.setCountry("US");
        }

        return schoolRepository.save(school);
    }

    @Override
    public Page<School> getAllSchools(Pageable pageable) {
        return schoolRepository.findAll(pageable);
    }

    @Override
    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    @Override
    public Optional<School> getSchoolById(String schoolId) {
        return schoolRepository.findById(schoolId);
    }

    @Override
    public Optional<School> getSchoolByCode(String schoolCode) {
        return schoolRepository.findBySchoolCode(schoolCode);
    }

    @Override
    public School updateSchool(String schoolId, School schoolDetails) {
        School existingSchool = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found with id: " + schoolId));

        // Check if school code is being changed and if new code already exists
        if (!existingSchool.getSchoolCode().equals(schoolDetails.getSchoolCode()) &&
            schoolRepository.existsBySchoolCode(schoolDetails.getSchoolCode())) {
            throw new RuntimeException("School code already exists: " + schoolDetails.getSchoolCode());
        }

        // Check if registration number is being changed and if new number already exists
        if (schoolDetails.getRegistrationNumber() != null &&
            !schoolDetails.getRegistrationNumber().equals(existingSchool.getRegistrationNumber()) &&
            schoolRepository.existsByRegistrationNumber(schoolDetails.getRegistrationNumber())) {
            throw new RuntimeException("Registration number already exists: " + schoolDetails.getRegistrationNumber());
        }



        // Update fields
        existingSchool.setSchoolCode(schoolDetails.getSchoolCode());
        existingSchool.setName(schoolDetails.getName());
        existingSchool.setAddress(schoolDetails.getAddress());
        existingSchool.setCity(schoolDetails.getCity());
        existingSchool.setState(schoolDetails.getState());
        existingSchool.setCountry(schoolDetails.getCountry());
        existingSchool.setPostalCode(schoolDetails.getPostalCode());
        existingSchool.setContactEmail(schoolDetails.getContactEmail());
        existingSchool.setContactPhone(schoolDetails.getContactPhone());
        existingSchool.setLogoUrl(schoolDetails.getLogoUrl());
        existingSchool.setWebsiteUrl(schoolDetails.getWebsiteUrl());
        existingSchool.setEstablishedYear(schoolDetails.getEstablishedYear());
        existingSchool.setSchoolType(schoolDetails.getSchoolType());
        existingSchool.setRegistrationNumber(schoolDetails.getRegistrationNumber());

        if (schoolDetails.getStatus() != null) {
            existingSchool.setStatus(schoolDetails.getStatus());
        }

        if (schoolDetails.getOnboardingCompleted() != null) {
            existingSchool.setOnboardingCompleted(schoolDetails.getOnboardingCompleted());
        }

        return schoolRepository.save(existingSchool);
    }

    @Override
    public School changeSchoolStatus(String schoolId, School.Status status) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found with id: " + schoolId));

        school.setStatus(status);
        return schoolRepository.save(school);
    }

    @Override
    public void deleteSchool(String schoolId) {
        if (!schoolRepository.existsById(schoolId)) {
            throw new RuntimeException("School not found with id: " + schoolId);
        }
        schoolRepository.deleteById(schoolId);
    }

    @Override
    public List<School> getSchoolsByStatus(School.Status status) {
        return schoolRepository.findByStatus(status);
    }

    @Override
    public List<School> getSchoolsByType(School.SchoolType schoolType) {
        return schoolRepository.findBySchoolType(schoolType);
    }

    @Override
    public List<School> searchSchoolsByName(String name) {
        return schoolRepository.findByNameContaining(name);
    }

    @Override
    public List<School> getSchoolsByCity(String city) {
        return schoolRepository.findByCity(city);
    }

    @Override
    public List<School> getSchoolsByState(String state) {
        return schoolRepository.findByState(state);
    }
}
