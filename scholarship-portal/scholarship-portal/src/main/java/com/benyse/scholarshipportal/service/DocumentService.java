
package com.benyse.scholarshipportal.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.benyse.scholarshipportal.entity.Document;
import com.benyse.scholarshipportal.repository.DocumentRepository;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Document not found")
                );
    }

    public Document saveDocument(Document document) {
        return documentRepository.save(document);
    }
}
