
package com.benyse.scholarshipportal.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.benyse.scholarshipportal.entity.Application;
import com.benyse.scholarshipportal.entity.Scholarship;
import com.benyse.scholarshipportal.entity.User;
import com.benyse.scholarshipportal.repository.ApplicationRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    // STUDENT: SUBMIT APPLICATION
    public Application submitApplication(
            User student,
            Scholarship scholarship,
            String motivation) {

        if (applicationRepository.existsByStudentIdAndScholarshipId(
                student.getId(), scholarship.getId())) {

            throw new IllegalArgumentException(
                    "You have already applied for this scholarship.");
        }

        Application application = new Application();

        application.setStudent(student);
        application.setScholarship(scholarship);
        application.setMotivation(motivation);
        application.setStatus("PENDING");

        return applicationRepository.save(application);
    }

    // STUDENT: GET OWN APPLICATIONS
    public List<Application> getStudentApplications(User student) {
        return applicationRepository.findByStudent(student);
    }

    // OFFICER: GET ALL APPLICATIONS
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    // OFFICER: UPDATE APPLICATION STATUS
    public Application updateStatus(Long id, String status) {

        if (!List.of("UNDER_REVIEW", "APPROVED", "REJECTED")
                .contains(status)) {

            throw new IllegalArgumentException(
                    "Invalid application status.");
        }

        Application application = applicationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found."));

        application.setStatus(status);

        return applicationRepository.save(application);
    }
}
