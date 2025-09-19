package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.entity.School;
import com.laitusneo.eschool.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/schools")
@CrossOrigin(origins = "*")
public class SchoolController {

    @Autowired
    private SchoolService schoolService;

    /**
     * Create a new school
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<?> createSchool(@Valid @RequestBody School school) {
        try {
            School createdSchool = schoolService.createSchool(school);
            return new ResponseEntity<>(createdSchool, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get all schools with pagination
     */
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<Page<School>> getAllSchools(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<School> schools = schoolService.getAllSchools(pageable);

        return ResponseEntity.ok(schools);
    }

    /**
     * Get all schools without pagination
     * Usage: GET /api/schools?unpaged
     */
    @PostMapping(params = "unpaged")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> getAllSchoolsList() {
        List<School> schools = schoolService.getAllSchools();
        return ResponseEntity.ok(schools);
    }

    /**
     * Get school by ID
     */
    @PostMapping("/{schoolId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<School> getSchoolById(@PathVariable String schoolId) {
        Optional<School> school = schoolService.getSchoolById(schoolId);
        return school.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get school by school code
     * Usage: GET /api/schools?code={schoolCode}
     */
    @PostMapping(params = "code")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<School> getSchoolByCode(@RequestParam String code) {
        Optional<School> school = schoolService.getSchoolByCode(code);
        return school.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update an existing school
     */
    @PutMapping("/{schoolId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<School> updateSchool(@PathVariable String schoolId, @RequestBody School schoolDetails) {
        try {
            School updatedSchool = schoolService.updateSchool(schoolId, schoolDetails);
            return ResponseEntity.ok(updatedSchool);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Change school status
     */
    @PatchMapping("/{schoolId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<School> changeSchoolStatus(
            @PathVariable String schoolId,
            @RequestBody Map<String, String> statusMap) {
        try {
            String statusStr = statusMap.get("status");
            School.Status status = School.Status.valueOf(statusStr.toUpperCase());
            School updatedSchool = schoolService.changeSchoolStatus(schoolId, status);
            return ResponseEntity.ok(updatedSchool);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a school
     */
    @DeleteMapping("/{schoolId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteSchool(@PathVariable String schoolId) {
        try {
            schoolService.deleteSchool(schoolId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get schools by status
     * Usage: GET /api/schools?status={status}
     */
    @GetMapping(params = "status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> getSchoolsByStatus(@RequestParam String status) {
        try {
            School.Status schoolStatus = School.Status.valueOf(status.toUpperCase());
            List<School> schools = schoolService.getSchoolsByStatus(schoolStatus);
            return ResponseEntity.ok(schools);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get schools by type
     * Usage: GET /api/schools?type={schoolType}
     */
    @PostMapping(params = "type")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> getSchoolsByType(@RequestParam String type) {
        try {
            School.SchoolType schoolType = School.SchoolType.valueOf(type.toUpperCase());
            List<School> schools = schoolService.getSchoolsByType(schoolType);
            return ResponseEntity.ok(schools);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Search schools by name
     * Usage: GET /api/schools?name={name}
     */
    @PostMapping(params = "name")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> searchSchoolsByName(@RequestParam String name) {
        List<School> schools = schoolService.searchSchoolsByName(name);
        return ResponseEntity.ok(schools);
    }

    /**
     * Get schools by city
     * Usage: GET /api/schools?city={city}
     */
    @GetMapping(params = "city")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> getSchoolsByCity(@RequestParam String city) {
        List<School> schools = schoolService.getSchoolsByCity(city);
        return ResponseEntity.ok(schools);
    }

    /**
     * Get schools by state
     * Usage: GET /api/schools?state={state}
     */
    @GetMapping(params = "state")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<List<School>> getSchoolsByState(@RequestParam String state) {
        List<School> schools = schoolService.getSchoolsByState(state);
        return ResponseEntity.ok(schools);
    }
}
