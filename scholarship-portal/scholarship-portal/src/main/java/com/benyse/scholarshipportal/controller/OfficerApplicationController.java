
package com.benyse.scholarshipportal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.benyse.scholarshipportal.service.ApplicationService;

@Controller
public class OfficerApplicationController {

    private final ApplicationService applicationService;

    public OfficerApplicationController(
            ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/officer/applications")
    public String viewApplications(Model model) {
        model.addAttribute(
            "applications",
            applicationService.getAllApplications()
        );
        return "officer-applications";
    }

    @PostMapping("/officer/applications/{id}/status")
    public String updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {
            applicationService.updateStatus(id, status);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Application status updated successfully!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Unable to update application status."
            );
        }

        return "redirect:/officer/applications";
    }
}
