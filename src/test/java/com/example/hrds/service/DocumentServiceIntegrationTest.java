package com.example.hrds.service;

import com.example.hrds.domain.entity.*;
import com.example.hrds.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class DocumentServiceIntegrationTest {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private TemplateRepository templateRepository;

    @Autowired
    private NumberSequenceRepository numberSequenceRepository;

    private Employee testEmployee;
    private Template testTemplate;

    @BeforeEach
    void setUp() {
        Department department = departmentRepository.findByCode("IT")
                .orElseGet(() -> {
                    Department dept = new Department();
                    dept.setName("Test IT Department");
                    dept.setCode("TEST_IT");
                    return departmentRepository.save(dept);
                });

        Position position = positionRepository.findByCode("DEV")
                .orElseGet(() -> {
                    Position pos = new Position();
                    pos.setName("Test Developer");
                    pos.setCode("TEST_DEV");
                    return positionRepository.save(pos);
                });

        testEmployee = new Employee();
        testEmployee.setFullName("Тестовый Сотрудник");
        testEmployee.setIin("123456789012");
        testEmployee.setEmail("test@company.com");
        testEmployee.setEmployedAt(LocalDate.now().minusYears(2));
        testEmployee.setDepartment(department);
        testEmployee.setPosition(position);
        testEmployee.setSalaryBase(new BigDecimal("500000"));
        testEmployee.setSalaryCurrency("KZT");
        testEmployee.setStatus(Employee.EmployeeStatus.ACTIVE);
        testEmployee = employeeRepository.save(testEmployee);

        testTemplate = new Template();
        testTemplate.setName("Тестовый шаблон справки");
        testTemplate.setType(Template.TemplateType.CERTIFICATE);
        testTemplate.setEngine(Template.TemplateEngine.HTML);
        testTemplate.setBody("<html><body>{{employee.fullName}} - {{employee.position}}</body></html>");
        testTemplate.setVersion(1);
        testTemplate.setIsActive(true);
        testTemplate = templateRepository.save(testTemplate);
    }

    @Test
    void shouldCreateDocumentSuccessfully() {
        Map<String, Object> data = new HashMap<>();
        data.put("includeSalary", true);

        Document document = documentService.createDocument(
                Document.DocumentType.CERTIFICATE,
                testEmployee.getId(),
                testTemplate.getId(),
                data
        );

        assertThat(document).isNotNull();
        assertThat(document.getType()).isEqualTo(Document.DocumentType.CERTIFICATE);
        assertThat(document.getEmployee().getId()).isEqualTo(testEmployee.getId());
        assertThat(document.getTemplateVersion().getId()).isEqualTo(testTemplate.getId());
        assertThat(document.getStatus()).isEqualTo(Document.DocumentStatus.DRAFT);
        assertThat(document.getMeta()).containsEntry("includeSalary", true);
    }

    @Test
    void shouldGenerateDocumentWithNumber() {
        Map<String, Object> data = new HashMap<>();
        Document document = documentService.createDocument(
                Document.DocumentType.CERTIFICATE,
                testEmployee.getId(),
                testTemplate.getId(),
                data
        );

        Document generatedDocument = documentService.generateDocument(document.getId());

        assertThat(generatedDocument.getNumber()).isNotNull();
        assertThat(generatedDocument.getNumber()).startsWith("CERT-");
        assertThat(generatedDocument.getDate()).isEqualTo(LocalDate.now());
        assertThat(generatedDocument.getStatus()).isEqualTo(Document.DocumentStatus.GENERATED);
    }

    @Test
    void shouldFailGenerationForNonDraftDocument() {
        Map<String, Object> data = new HashMap<>();
        Document document = documentService.createDocument(
                Document.DocumentType.CERTIFICATE,
                testEmployee.getId(),
                testTemplate.getId(),
                data
        );

        documentService.generateDocument(document.getId());

        assertThrows(RuntimeException.class, () -> {
            documentService.generateDocument(document.getId());
        });
    }

    @Test
    void shouldCancelDocument() {
        Map<String, Object> data = new HashMap<>();
        Document document = documentService.createDocument(
                Document.DocumentType.CERTIFICATE,
                testEmployee.getId(),
                testTemplate.getId(),
                data
        );

        Document cancelledDocument = documentService.cancelDocument(document.getId());

        assertThat(cancelledDocument.getStatus()).isEqualTo(Document.DocumentStatus.CANCELLED);
    }

    @Test
    void shouldFailCreateDocumentWithInvalidEmployee() {
        Map<String, Object> data = new HashMap<>();
        String invalidEmployeeId = "00000000-0000-0000-0000-000000000000";

        assertThrows(RuntimeException.class, () -> {
            documentService.createDocument(
                    Document.DocumentType.CERTIFICATE,
                    java.util.UUID.fromString(invalidEmployeeId),
                    testTemplate.getId(),
                    data
            );
        });
    }

    @Test
    void shouldUseLatestTemplateWhenTemplateIdIsNull() {
        Map<String, Object> data = new HashMap<>();

        Document document = documentService.createDocument(
                Document.DocumentType.CERTIFICATE,
                testEmployee.getId(),
                null,
                data
        );

        assertThat(document.getTemplateVersion()).isNotNull();
        assertThat(document.getTemplateVersion().getType()).isEqualTo(Template.TemplateType.CERTIFICATE);
        assertThat(document.getTemplateVersion().getIsActive()).isTrue();
    }
}
