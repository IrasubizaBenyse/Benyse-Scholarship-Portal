
package com.benyse.scholarshipportal.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.benyse.scholarshipportal.entity.User;
import com.benyse.scholarshipportal.repository.UserRepository;

@Controller
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/profile")
    public String viewProfile(
            Authentication authentication,
            Model model) {

        User student =
                userRepository.findByEmail(authentication.getName());

        if (student == null) {
            throw new IllegalArgumentException("User not found");
        }

        model.addAttribute("student", student);

        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            Authentication authentication,
            @RequestParam String fullName,
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        User student =
                userRepository.findByEmail(authentication.getName());

        if (student == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Full Name and Email are required.");

            return "redirect:/profile";
        }

        String newEmail = email.trim();

        User existingUser = userRepository.findByEmail(newEmail);

        if (existingUser != null
                && !existingUser.getId().equals(student.getId())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This email is already used by another account.");

            return "redirect:/profile";
        }

        student.setFullName(fullName.trim());
        student.setEmail(newEmail);

        userRepository.save(student);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your profile has been updated successfully.");

        return "redirect:/profile";
    }

    @PostMapping("/profile/photo")
    public String updateProfilePhoto(
            Authentication authentication,
            @RequestParam("photo") MultipartFile photo,
            RedirectAttributes redirectAttributes) {

        User student =
                userRepository.findByEmail(authentication.getName());

        if (student == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (photo == null || photo.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a photo first.");

            return "redirect:/profile";
        }

        if (photo.getSize() > 5 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Photo must not exceed 5MB.");

            return "redirect:/profile";
        }

        String contentType = photo.getContentType();
        String extension;

        if ("image/jpeg".equals(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equals(contentType)) {
            extension = ".png";
        } else if ("image/webp".equals(contentType)) {
            extension = ".webp";
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Only JPG, PNG and WEBP images are allowed.");

            return "redirect:/profile";
        }

        try {
            Path uploadPath = Paths.get("uploads", "profiles")
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            String fileName =
                    UUID.randomUUID().toString() + extension;

            Path destination =
                    uploadPath.resolve(fileName).normalize();

            if (!destination.startsWith(uploadPath)) {
                throw new IOException("Invalid file path");
            }

            Files.copy(photo.getInputStream(), destination);

            student.setProfilePhoto(
                    "/profile-photos/" + fileName);

            userRepository.save(student);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Profile photo updated successfully!");

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Failed to upload photo. Please try again.");
        }

        return "redirect:/profile";
    }
}
