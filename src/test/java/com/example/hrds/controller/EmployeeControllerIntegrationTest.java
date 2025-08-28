package com.example.hrds.controller;

import com.example.hrds.dto.request.CreateEmployeeRequest;
import com.example.hrds.dto.request.LoginRequest;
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

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
public class EmployeeControllerIntegrationTest {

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
    void shouldCreateEmployeeSuccessfully() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setFullName("Тестовый Сотрудник");
        request.setIin("123456789012");
        request.setEmail("test.employee@company.com");
        request.setPhone("+7 777 123 45 67");
        request.setBirthDate(LocalDate.of(1990, 1, 15));
        request.setEmployedAt(LocalDate.now());
        request.setDepartmentId(testDepartment.getId());
        request.setPositionId(testPosition.getId());
        request.setEmploymentType("FULL");
        request.setSalaryBase(new BigDecimal("500000"));
        request.setSalaryCurrency("KZT");
        request.setWorkSchedule("Пн-Пт 9:00-18:00");

        MvcResult result = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Тестовый Сотрудник"))
                .andExpect(jsonPath("$.iin").value("123456789012"))
                .andExpect(jsonPath("$.email").value("test.employee@company.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.salaryBase").value(500000))
                .andExpect(jsonPath("$.salaryCurrency").value("KZT"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        System.out.println("Created employee: " + response);
    }

    @Test
    void shouldValidateEmployeeFields() throws Exception {
        CreateEmployeeRequest invalidRequest = new CreateEmployeeRequest();

        mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetEmployeesWithPagination() throws Exception {
        mockMvc.perform(get("/api/v1/employees?page=0&size=10")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageable").exists())
                .andExpect(jsonPath("$.totalElements").exists());
    }

    @Test
    void shouldFilterEmployeesByDepartment() throws Exception {
        CreateEmployeeRequest request = createValidEmployeeRequest();

        MvcResult createResult = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        mockMvc.perform(get("/api/v1/employees?deptId=" + testDepartment.getId())
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void shouldGetEmployeeById() throws Exception {
        CreateEmployeeRequest request = createValidEmployeeRequest();

        MvcResult createResult = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String createResponse = createResult.getResponse().getContentAsString();
        String employeeId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/v1/employees/" + employeeId)
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId))
                .andExpect(jsonPath("$.fullName").value(request.getFullName()));
    }

    @Test
    void shouldUpdateEmployee() throws Exception {
        CreateEmployeeRequest createRequest = createValidEmployeeRequest();

        MvcResult createResult = mockMvc.perform(post("/api/v1/employees")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String createResponse = createResult.getResponse().getContentAsString();
        String employeeId = objectMapper.readTree(createResponse).get("id").asText();

        CreateEmployeeRequest updateRequest = createValidEmployeeRequest();
        updateRequest.setFullName("Обновленное Имя");
        updateRequest.setSalaryBase(new BigDecimal("600000"));

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Обновленное Имя"))
                .andExpect(jsonPath("$.salaryBase").value(600000));
    }

    @Test
    void shouldRequireAuthenticationForEmployeeOperations() throws Exception {
        CreateEmployeeRequest request = createValidEmployeeRequest();

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isUnauthorized());
    }

    private CreateEmployeeRequest createValidEmployeeRequest() {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setFullName("Тестовый Сотрудник " + System.currentTimeMillis());
        request.setIin(String.valueOf(System.currentTimeMillis()).substring(0, 12));
        request.setEmail("test" + System.currentTimeMillis() + "@company.com");
        request.setPhone("+7 777 123 45 67");
        request.setBirthDate(LocalDate.of(1990, 1, 15));
        request.setEmployedAt(LocalDate.now());
        request.setDepartmentId(testDepartment.getId());
        request.setPositionId(testPosition.getId());
        request.setEmploymentType("FULL");
        request.setSalaryBase(new BigDecimal("500000"));
        request.setSalaryCurrency("KZT");
        request.setWorkSchedule("Пн-Пт 9:00-18:00");
        return request;
    }
}
