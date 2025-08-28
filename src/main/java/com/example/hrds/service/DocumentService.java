package com.example.hrds.service;

import com.example.hrds.domain.entity.Document;
import com.example.hrds.domain.entity.Employee;
import com.example.hrds.domain.entity.FileStorage;
import com.example.hrds.domain.entity.Template;
import com.example.hrds.repository.DocumentRepository;
import com.example.hrds.repository.EmployeeRepository;
import com.example.hrds.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final TemplateRepository templateRepository;
    private final NumberingService numberingService;
    private final PdfGenerationService pdfGenerationService;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    public Document createDocument(Document.DocumentType type, UUID employeeId, UUID templateId, Map<String, Object> data) {
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new RuntimeException("Employee not found"));

        Template template = null;
        if (templateId != null) {
            template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        } else {
            template = templateRepository.findLatestActiveByType(Template.TemplateType.valueOf(type.name()))
                .orElseThrow(() -> new RuntimeException("No active template found for type: " + type));
        }

        Document document = new Document();
        document.setType(type);
        document.setEmployee(employee);
        document.setTemplateVersion(template);
        document.setMeta(data);
        document.setStatus(Document.DocumentStatus.DRAFT);

        Document savedDocument = documentRepository.save(document);
        auditService.logAction("CREATE", "Document", savedDocument.getId(), null);

        return savedDocument;
    }

    public Document generateDocument(UUID documentId) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));

        if (document.getStatus() != Document.DocumentStatus.DRAFT) {
            throw new RuntimeException("Document must be in DRAFT status to generate");
        }

        String number = numberingService.generateNumber(document.getType().name());
        document.setNumber(number);
        document.setDate(LocalDate.now());

        byte[] pdfBytes = pdfGenerationService.generatePdf(document);
        String filename = String.format("%s_%s.pdf", document.getType().name(), number);

        FileStorage fileStorage = fileStorageService.saveFile(pdfBytes, filename, "application/pdf");
        document.setFile(fileStorage);

        document.setStatus(Document.DocumentStatus.GENERATED);

        Document savedDocument = documentRepository.save(document);
        auditService.logAction("GENERATE", "Document", savedDocument.getId(), null);

        return savedDocument;
    }

    @Transactional(readOnly = true)
    public Page<Document> findDocuments(Document.DocumentType type, Document.DocumentStatus status,
                                      UUID employeeId, LocalDate from, LocalDate to, Pageable pageable) {
        return documentRepository.findByFilters(type, status, employeeId, from, to, pageable);
    }

    @Transactional(readOnly = true)
    public Document findById(UUID id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Document not found"));
    }

    public Document cancelDocument(UUID documentId) {
        Document document = findById(documentId);
        document.setStatus(Document.DocumentStatus.CANCELLED);

        Document savedDocument = documentRepository.save(document);
        auditService.logAction("CANCEL", "Document", savedDocument.getId(), null);

        return savedDocument;
    }
}
