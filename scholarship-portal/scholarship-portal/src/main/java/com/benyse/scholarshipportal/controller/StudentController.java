
package com.benyse.scholarshipportal.controller;

import com.benyse.scholarshipportal.entity.Document;
import com.benyse.scholarshipportal.service.DocumentService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.security.Principal;
import java.util.UUID;

@Controller
public class StudentController {

    private final DocumentService documentService;

    private final Path uploadDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    public StudentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/student/documents")
    public String showUploadForm() {
        return "student-documents";
    }

    @PostMapping("/student/documents/upload")
    public String uploadDocument(
            @RequestParam("file") MultipartFile file,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select a file.");
            return "redirect:/student/documents";
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute(
                    "error", "Maximum file size is 5 MB.");
            return "redirect:/student/documents";
        }

        String contentType = file.getContentType();

        if (!"application/pdf".equals(contentType)
                && !"image/jpeg".equals(contentType)
                && !"image/png".equals(contentType)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Only PDF, JPG and PNG files are allowed.");
            return "redirect:/student/documents";
        }

        try {
            Files.createDirectories(uploadDirectory);

            String originalName = Paths.get(file.getOriginalFilename())
                    .getFileName().toString();

            String storedName = UUID.randomUUID() + "_" + originalName;

            Path destination = uploadDirectory.resolve(storedName).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IOException("Invalid file path.");
            }

            Files.copy(file.getInputStream(), destination);

            Document document = new Document();
            document.setFileName(originalName);
            document.setStoredName(storedName);
            document.setDocumentType(contentType);
            document.setStudentEmail(principal.getName());
            document.setDescription("Student uploaded document");

            documentService.saveDocument(document);

            redirectAttributes.addFlashAttribute(
                    "success", "Document uploaded and saved successfully!");

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "Upload failed. Please try again.");
        }

        return "redirect:/student/documents";
    }
}
