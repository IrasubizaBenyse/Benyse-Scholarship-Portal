
package com.benyse.scholarshipportal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.benyse.scholarshipportal.entity.Scholarship;
import com.benyse.scholarshipportal.repository.UserRepository;
import com.benyse.scholarshipportal.service.ScholarshipService;

@Controller
public class OfficerController {

    private final ScholarshipService scholarshipService;
    private final UserRepository userRepository;

    public OfficerController(
            ScholarshipService scholarshipService,
            UserRepository userRepository) {

        this.scholarshipService = scholarshipService;
        this.userRepository = userRepository;
    }

    @GetMapping("/officer/dashboard")
    public String officerDashboard() {
        return "officer-dashboard";
    }

    @GetMapping("/officer/scholarships/new")
    public String showAddScholarshipForm(Model model) {
        model.addAttribute("scholarship", new Scholarship());
        return "add-scholarship";
    }

    @PostMapping("/officer/scholarships")
    public String publishScholarship(
            @ModelAttribute Scholarship scholarship,
            RedirectAttributes redirectAttributes) {

        scholarship.setActive(true);
        scholarshipService.saveScholarship(scholarship);

        redirectAttributes.addFlashAttribute(
            "successMessage",
            "Scholarship published successfully!"
        );

        return "redirect:/officer/dashboard";
    }

    @GetMapping("/officer/students")
    public String manageStudents(Model model) {

        model.addAttribute(
            "students",
            userRepository.findByRoleIgnoreCase("STUDENT")
        );

        return "officer-students";
    }
}
