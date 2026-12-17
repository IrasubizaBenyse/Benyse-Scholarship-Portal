package com.benyse.scholarshipportal.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.benyse.scholarshipportal.entity.User;
import com.benyse.scholarshipportal.repository.UserRepository;
import com.benyse.scholarshipportal.service.ApplicationService;

@Controller
public class MyApplicationsController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    public MyApplicationsController(
            ApplicationService applicationService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/applications")
    public String showMyApplications(
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(
                authentication.getName()
        );

        if (student == null) {
            throw new IllegalArgumentException("Student not found");
        }

        model.addAttribute(
                "applications",
                applicationService.getStudentApplications(student)
        );

        model.addAttribute("student", student);

        return "my-applications";
    }
}
