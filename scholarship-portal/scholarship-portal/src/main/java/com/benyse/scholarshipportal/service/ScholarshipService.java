
package com.benyse.scholarshipportal.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.benyse.scholarshipportal.entity.Scholarship;
import com.benyse.scholarshipportal.repository.ScholarshipRepository;

@Service
public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;

    public ScholarshipService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    // Get all active scholarships for students
    public List<Scholarship> getAvailableScholarships() {
        return scholarshipRepository.findByActiveTrue();
    }

    // Get one scholarship by ID
    public Optional<Scholarship> getScholarshipById(Long id) {
        return scholarshipRepository.findById(id);
    }

    // Save or update scholarship
    public Scholarship saveScholarship(Scholarship scholarship) {
        return scholarshipRepository.save(scholarship);
    }

    // Get all scholarships for officer
    public List<Scholarship> getAllScholarships() {
        return scholarshipRepository.findAll();
    }

    // Delete scholarship
    public void deleteScholarship(Long id) {
        scholarshipRepository.deleteById(id);
    }
}
