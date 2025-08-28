package com.example.hrds.integration;

import com.example.hrds.dto.request.CreateDocumentRequest;
import com.example.hrds.dto.request.CreateEmployeeRequest;
import com.example.hrds.dto.request.LoginRequest;
import com.example.hrds.domain.entity.Document;
import com.example.hrds.domain.entity.Department;
import com.example.hrds.domain.entity.Position;
import com.example.hrds.repository.DepartmentRepository;
import com.example.hrds.repository.PositionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@Transactional
@ActiveProfiles("test")
public class HrWorkflowIntegrationTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PositionRepository positionRepository;

    private String accessToken;
    private Department testDepartment;
    private Position testPosition;

    @BeforeEach
    void setUp() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("admin123");

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        accessToken = objectMapper.readTree(loginResponse).get("accessToken").asText();

        testDepartment = departmentRepository.findByCode("IT").orElseThrow();
        testPosition = positionRepository.findByCode("DEV").orElseThrow();
    }

    @Test
    void shouldCompleteFullEmployeeAndDocumentWorkflow() throws Exception {
        System.out.println("=== Начинаем полный workflow теста HR системы ===");

        System.out.println("\n1. Создаем нового сотрудника...");

        CreateEmployeeRequest employeeRequest = new CreateEmployeeRequest();
        employeeRequest.setFullName("Иванов Иван Иванович");
        employeeRequest.setIin("990101123456");
        employeeRequest.setEmail("ivanov@testcompany.com");
        employeeRequest.setPhone("+7 777 123 45 67");
        employeeRequest.setBirthDate(LocalDate.of(1990, 1, 1));
        employeeRequest.setEmployedAt(LocalDate.now().minusMonths(6));
        employeeRequest.setDepartmentId(testDepartment.getId());
        employeeRequest.setPositionId(testPosition.getId());
        employeeRequest.setEmploymentType("FULL");
        employeeRequest.setSalaryBase(new BigDecimal("750000"));
        employeeRequest.setSalaryCurrency("KZT");
        employeeRequest.setWorkSchedule("Понедельник-Пятница 9:00-18:00");

        MvcResult employeeResult = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Иванов Иван Иванович"))
                .andExpect(jsonPath("$.salaryBase").value(750000))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        String employeeResponse = employeeResult.getResponse().getContentAsString();
        String employeeId = objectMapper.readTree(employeeResponse).get("id").asText();

        System.out.println("✓ Сотрудник создан с ID: " + employeeId);

        System.out.println("\n2. Проверяем список сотрудников...");

        mockMvc.perform(get("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").exists());

        System.out.println("✓ Список сотрудников получен успешно");

        System.out.println("\n3. Создаем справку с места работы...");

        CreateDocumentRequest certificateRequest = new CreateDocumentRequest();
        certificateRequest.setType(Document.DocumentType.CERTIFICATE);
        certificateRequest.setEmployeeId(java.util.UUID.fromString(employeeId));

        Map<String, Object> certificateData = new HashMap<>();
        certificateData.put("includeSalary", true);
        certificateData.put("purpose", "По месту требования");
        certificateRequest.setData(certificateData);

        MvcResult certificateResult = mockMvc.perform(post("/api/v1/documents")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(certificateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CERTIFICATE"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.employee.id").value(employeeId))
                .andReturn();

        String certificateResponse = certificateResult.getResponse().getContentAsString();
        String certificateId = objectMapper.readTree(certificateResponse).get("id").asText();

        System.out.println("✓ Справка создана с ID: " + certificateId);

        System.out.println("\n4. Генерируем PDF документ...");

        MvcResult generateResult = mockMvc.perform(post("/api/v1/documents/" + certificateId + "/generate")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("GENERATED"))
                .andExpect(jsonPath("$.number").exists())
                .andExpect(jsonPath("$.date").exists())
                .andReturn();

        String generateResponse = generateResult.getResponse().getContentAsString();
        String documentNumber = objectMapper.readTree(generateResponse).get("number").asText();

        System.out.println("✓ PDF сгенерирован, номер документа: " + documentNumber);
        assertThat(documentNumber).matches("CERT-\\d{8}-\\d{4}");

        System.out.println("\n5. Проверяем список документов сотрудника...");

        mockMvc.perform(get("/api/v1/documents?employeeId=" + employeeId)
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].number").value(documentNumber))
                .andExpect(jsonPath("$.content[0].type").value("CERTIFICATE"));

        System.out.println("✓ Документ найден в списке");

        System.out.println("\n6. Создаем трудовой договор...");

        CreateDocumentRequest contractRequest = new CreateDocumentRequest();
        contractRequest.setType(Document.DocumentType.CONTRACT);
        contractRequest.setEmployeeId(java.util.UUID.fromString(employeeId));

        Map<String, Object> contractData = new HashMap<>();
        contractData.put("effectiveFrom", "2024-01-01");
        contractData.put("probationPeriod", 3);
        contractData.put("workingHours", "40 часов в неделю");
        contractRequest.setData(contractData);

        MvcResult contractResult = mockMvc.perform(post("/api/v1/documents")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(contractRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CONTRACT"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        String contractResponse = contractResult.getResponse().getContentAsString();
        String contractId = objectMapper.readTree(contractResponse).get("id").asText();

        System.out.println("✓ Трудовой договор создан с ID: " + contractId);

        System.out.println("\n7. Проверяем общее количество документов...");

        mockMvc.perform(get("/api/v1/documents?employeeId=" + employeeId)
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        System.out.println("✓ Все документы учтены корректно");

        System.out.println("\n8. Обновляем данные сотрудника...");

        CreateEmployeeRequest updateRequest = new CreateEmployeeRequest();
        updateRequest.setFullName("Иванов Иван Иванович");
        updateRequest.setIin("990101123456");
        updateRequest.setEmail("ivanov.updated@testcompany.com");
        updateRequest.setPhone("+7 777 999 88 77");
        updateRequest.setBirthDate(LocalDate.of(1990, 1, 1));
        updateRequest.setEmployedAt(LocalDate.now().minusMonths(6));
        updateRequest.setDepartmentId(testDepartment.getId());
        updateRequest.setPositionId(testPosition.getId());
        updateRequest.setEmploymentType("FULL");
        updateRequest.setSalaryBase(new BigDecimal("850000")); // Повышение зарплаты
        updateRequest.setSalaryCurrency("KZT");
        updateRequest.setWorkSchedule("Понедельник-Пятница 9:00-18:00");

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ivanov.updated@testcompany.com"))
                .andExpect(jsonPath("$.salaryBase").value(850000));

        System.out.println("✓ Данные сотрудника обновлены (новая зарплата: 850,000 KZT)");

        System.out.println("\n=== WORKFLOW ТЕСТ УСПЕШНО ЗАВЕРШЕН ===");
        System.out.println("✓ Создан сотрудник");
        System.out.println("✓ Создана справка с места работы");
        System.out.println("✓ Сгенерирован PDF с номером: " + documentNumber);
        System.out.println("✓ Создан трудовой договор");
        System.out.println("✓ Обновлены данные сотрудника");
        System.out.println("✓ Все операции прошли с корректной авторизацией");
    }

    @Test
    void shouldHandleDocumentCancellation() throws Exception {
        System.out.println("=== Тест отмены документа ===");

        String employeeId = createTestEmployee();

        String documentId = createTestCertificate(employeeId);

        mockMvc.perform(post("/api/v1/documents/" + documentId + "/cancel")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        System.out.println("✓ Документ успешно отменен");
    }

    @Test
    void shouldValidateDocumentCreationWithInvalidData() throws Exception {
        System.out.println("=== Тест валидации данных документа ===");

        CreateDocumentRequest invalidRequest = new CreateDocumentRequest();

        mockMvc.perform(post("/api/v1/documents")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        System.out.println("✓ Валидация работает корректно");
    }

    private String createTestEmployee() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setFullName("Test Employee " + System.currentTimeMillis());
        request.setIin(String.valueOf(System.currentTimeMillis()).substring(0, 12));
        request.setEmail("test" + System.currentTimeMillis() + "@company.com");
        request.setEmployedAt(LocalDate.now());
        request.setDepartmentId(testDepartment.getId());
        request.setPositionId(testPosition.getId());
        request.setSalaryBase(new BigDecimal("500000"));

        MvcResult result = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private String createTestCertificate(String employeeId) throws Exception {
        CreateDocumentRequest request = new CreateDocumentRequest();
        request.setType(Document.DocumentType.CERTIFICATE);
        request.setEmployeeId(java.util.UUID.fromString(employeeId));
        request.setData(Map.of("includeSalary", false));

        MvcResult result = mockMvc.perform(post("/api/v1/documents")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
