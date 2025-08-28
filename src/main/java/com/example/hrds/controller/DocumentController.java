package com.example.hrds.controller;

import com.example.hrds.domain.entity.Document;
import com.example.hrds.dto.request.CreateDocumentRequest;
import com.example.hrds.service.DocumentService;
import com.example.hrds.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Document management APIs")
public class DocumentController {

    private final DocumentService documentService;
    private final FileStorageService fileStorageService;

    @Operation(summary = "Create new document")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER')")
    public ResponseEntity<Document> createDocument(@Valid @RequestBody CreateDocumentRequest request) {
        Document document = documentService.createDocument(
            request.getType(),
            request.getEmployeeId(),
            request.getTemplateId(),
            request.getData()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @Operation(summary = "Get documents with filters")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER')")
    public ResponseEntity<Page<Document>> getDocuments(
            @RequestParam(required = false) Document.DocumentType type,
            @RequestParam(required = false) Document.DocumentStatus status,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            Pageable pageable) {
        Page<Document> documents = documentService.findDocuments(type, status, employeeId, from, to, pageable);
        return ResponseEntity.ok(documents);
    }

    @Operation(summary = "Get document by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER') or @documentService.canAccessDocument(#id, authentication)")
    public ResponseEntity<Document> getDocument(@PathVariable UUID id) {
        Document document = documentService.findById(id);
        return ResponseEntity.ok(document);
    }

    @Operation(summary = "Generate PDF document")
    @PostMapping("/{id}/generate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<Document> generateDocument(@PathVariable UUID id) {
        Document document = documentService.generateDocument(id);
        return ResponseEntity.ok(document);
    }

    @Operation(summary = "Download document file")
    @GetMapping("/{id}/file")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER') or @documentService.canAccessDocument(#id, authentication)")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable UUID id) {
        Document document = documentService.findById(id);

        if (document.getFile() == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] content = fileStorageService.getFileContent(document.getFile().getId());

        return ResponseEntity.ok()
            .header("Content-Type", document.getFile().getContentType())
            .header("Content-Disposition", "attachment; filename=\"" + document.getFile().getOriginalFilename() + "\"")
            .body(content);
    }

    @Operation(summary = "Cancel document")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<Document> cancelDocument(@PathVariable UUID id) {
        Document document = documentService.cancelDocument(id);
        return ResponseEntity.ok(document);
    }
}
