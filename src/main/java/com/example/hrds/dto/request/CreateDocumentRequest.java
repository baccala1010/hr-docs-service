package com.example.hrds.dto.request;

import com.example.hrds.domain.entity.Document;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class CreateDocumentRequest {

    @NotNull(message = "Document type is required")
    private Document.DocumentType type;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    private UUID templateId;

    private Map<String, Object> data;
}
