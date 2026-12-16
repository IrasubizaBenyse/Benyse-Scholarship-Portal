
package com.benyse.scholarshipportal.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.benyse.scholarshipportal.service.UserService;

@Controller
public class RegistrationController {

    private final UserService userService;

    @Value("${app.officer.registration-code}")
    private String officerRegistrationCode;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerAccount(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam(required = false) String officerCode,
            RedirectAttributes redirectAttributes) {

        try {

            if (!role.equals("STUDENT") && !role.equals("OFFICER")) {
                throw new IllegalArgumentException("Invalid account role.");
            }

            if (role.equals("OFFICER")) {
                if (officerCode == null ||
                    !officerRegistrationCode.equals(officerCode)) {

                    throw new IllegalArgumentException(
                        "Incorrect Officer authorization code."
                    );
                }
            }

            userService.registerAccount(
                fullName,
                email,
                password,
                role
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Registration successful! You can now log in."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );

            return "redirect:/register";
        }
    }
}
