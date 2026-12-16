
package com.benyse.scholarshipportal.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.benyse.scholarshipportal.entity.Scholarship;
import com.benyse.scholarshipportal.service.ScholarshipService;

@Controller
public class ScholarshipController {

    private final ScholarshipService scholarshipService;

    public ScholarshipController(ScholarshipService scholarshipService) {
        this.scholarshipService = scholarshipService;
    }

    // STUDENT: VIEW AND FILTER SCHOLARSHIPS
    @GetMapping("/scholarships")
    public String showScholarships(
            @RequestParam(required = false) String fieldOfStudy,
            Model model) {

        List<Scholarship> scholarships =
                scholarshipService.getAvailableScholarships();

        if (fieldOfStudy != null && !fieldOfStudy.trim().isEmpty()) {

            String selectedField = fieldOfStudy.trim();

            scholarships = scholarships.stream()
                    .filter(s -> s.getFieldOfStudy() != null
                            && s.getFieldOfStudy().trim()
                                    .equalsIgnoreCase(selectedField))
                    .toList();
        }

        model.addAttribute("scholarships", scholarships);
        model.addAttribute("selectedField", fieldOfStudy);

        return "scholarships";
    }

    // OFFICER: VIEW ALL SCHOLARSHIPS
    @GetMapping("/officer/scholarships")
    public String manageScholarships(Model model) {

        model.addAttribute(
                "scholarships",
                scholarshipService.getAllScholarships()
        );

        return "officer-scholarships";
    }

    // OFFICER: ADD SCHOLARSHIP FORM
    @GetMapping("/officer/scholarships/add")
    public String addScholarshipForm(Model model) {

        model.addAttribute("scholarship", new Scholarship());

        return "scholarship-form";
    }

    // OFFICER: SAVE SCHOLARSHIP
    @PostMapping("/officer/scholarships/save")
    public String saveScholarship(
            @ModelAttribute Scholarship scholarship) {

        scholarship.setActive(true);
        scholarshipService.saveScholarship(scholarship);

        return "redirect:/officer/scholarships";
    }

    // OFFICER: EDIT SCHOLARSHIP
    @GetMapping("/officer/scholarships/edit/{id}")
    public String editScholarship(
            @PathVariable Long id,
            Model model) {

        Optional<Scholarship> scholarship =
                scholarshipService.getScholarshipById(id);

        if (scholarship.isEmpty()) {
            return "redirect:/officer/scholarships";
        }

        model.addAttribute("scholarship", scholarship.get());

        return "scholarship-form";
    }

    // OFFICER: DELETE SCHOLARSHIP
    @PostMapping("/officer/scholarships/delete/{id}")
    public String deleteScholarship(@PathVariable Long id) {

        scholarshipService.deleteScholarship(id);

        return "redirect:/officer/scholarships";
    }
}
