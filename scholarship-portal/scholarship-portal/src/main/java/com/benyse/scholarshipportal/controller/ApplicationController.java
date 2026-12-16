
package com.benyse.scholarshipportal.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.benyse.scholarshipportal.entity.Scholarship;
import com.benyse.scholarshipportal.entity.User;
import com.benyse.scholarshipportal.repository.UserRepository;
import com.benyse.scholarshipportal.service.ApplicationService;
import com.benyse.scholarshipportal.service.ScholarshipService;

@Controller
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ScholarshipService scholarshipService;
    private final UserRepository userRepository;

    public ApplicationController(
            ApplicationService applicationService,
            ScholarshipService scholarshipService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.scholarshipService = scholarshipService;
        this.userRepository = userRepository;
    }

    // STUDENT: View My Applications
    @GetMapping("/student/applications")
    public String viewMyApplications(
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName());

        if (student == null) {
            throw new IllegalArgumentException("Student not found");
        }

        model.addAttribute("student", student);

        model.addAttribute(
                "applications",
                applicationService.getStudentApplications(student)
        );

        return "my-applications";
    }

    // STUDENT: Display Application Form
    @GetMapping("/apply/{id}")
    public String showApplicationForm(
            @PathVariable Long id,
            Model model) {

        Scholarship scholarship = scholarshipService
                .getScholarshipById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Scholarship not found"));

        model.addAttribute("scholarship", scholarship);

        return "apply";
    }

    // STUDENT: Submit Application
    @PostMapping("/apply/{id}")
    public String submitApplication(
            @PathVariable Long id,
            @RequestParam String motivation,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User student = userRepository.findByEmail(authentication.getName());

        if (student == null) {
            throw new IllegalArgumentException("Student not found");
        }

        Scholarship scholarship = scholarshipService
                .getScholarshipById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Scholarship not found"));

        try {
            applicationService.submitApplication(
                    student,
                    scholarship,
                    motivation
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your application has been submitted successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/scholarships";
    }
}
