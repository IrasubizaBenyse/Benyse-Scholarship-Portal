
package com.benyse.scholarshipportal.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.benyse.scholarshipportal.entity.Document;
import com.benyse.scholarshipportal.service.DocumentService;

@Controller
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/documents")
    public String showDocuments(Model model) {
        model.addAttribute(
            "documents",
            documentService.getAllDocuments()
        );
        return "documents";
    }

    @GetMapping("/documents/{id}/view")
    public ResponseEntity<Resource> viewDocument(
            @PathVariable Long id) throws IOException {

        Document document = documentService.getDocumentById(id);

        Path filePath = Path.of("uploads")
                .resolve(document.getStoredName())
                .normalize();

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(filePath);

        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"" + document.getFileName() + "\""
                )
                .body(resource);
    }

    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id) throws IOException {

        Document document = documentService.getDocumentById(id);

        Path filePath = Path.of("uploads")
                .resolve(document.getStoredName())
                .normalize();

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + document.getFileName() + "\""
                )
                .body(resource);
    }
}
