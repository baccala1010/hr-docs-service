package com.example.hrds.service;

import com.example.hrds.domain.entity.Document;
import com.example.hrds.domain.entity.Employee;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PdfGenerationService {

    private final TemplateEngine templateEngine;

    @Value("${company.name:ООО 'Компания'}")
    private String companyName;

    @Value("${company.bin:123456789012}")
    private String companyBin;

    @Value("${company.address:г. Алматы, ул. Примерная, д. 1}")
    private String companyAddress;

    public byte[] generatePdf(Document document) {
        try {
            Context context = new Context();
            context.setVariables(prepareTemplateVariables(document));

            String htmlContent = templateEngine.process(getTemplateNameForType(document.getType()), context);

            return convertHtmlToPdf(htmlContent);

        } catch (Exception e) {
            log.error("Error generating PDF for document {}", document.getId(), e);
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private Map<String, Object> prepareTemplateVariables(Document document) {
        Map<String, Object> variables = new HashMap<>();

        Employee employee = document.getEmployee();

        Map<String, Object> employeeVars = new HashMap<>();
        employeeVars.put("fullName", employee.getFullName());
        employeeVars.put("iin", employee.getIin());
        employeeVars.put("email", employee.getEmail());
        employeeVars.put("phone", employee.getPhone());
        employeeVars.put("hireDate", formatDate(employee.getEmployedAt()));
        employeeVars.put("salaryBase", employee.getSalaryBase());
        employeeVars.put("salaryCurrency", employee.getSalaryCurrency());

        if (employee.getPosition() != null) {
            employeeVars.put("position", employee.getPosition().getName());
        }

        if (employee.getDepartment() != null) {
            employeeVars.put("department", employee.getDepartment().getName());
        }

        if (employee.getManager() != null) {
            employeeVars.put("managerName", employee.getManager().getFullName());
        }

        if (employee.getEmployedAt() != null) {
            int experienceYears = LocalDate.now().getYear() - employee.getEmployedAt().getYear();
            employeeVars.put("experienceYears", experienceYears);
        }

        variables.put("employee", employeeVars);

        Map<String, Object> companyVars = new HashMap<>();
        companyVars.put("name", companyName);
        companyVars.put("bin", companyBin);
        companyVars.put("address", companyAddress);
        variables.put("company", companyVars);

        if (document.getMeta() != null) {
            variables.putAll(document.getMeta());
        }

        Map<String, Object> docVars = new HashMap<>();
        docVars.put("number", document.getNumber());
        docVars.put("date", formatDate(document.getDate()));
        variables.put("document", docVars);

        variables.put("now", formatDate(LocalDate.now()));

        if (employee.getSalaryBase() != null) {
            variables.put("salaryInWords", convertNumberToWords(employee.getSalaryBase()));
        }

        return variables;
    }

    private String getTemplateNameForType(Document.DocumentType type) {
        return switch (type) {
            case CERTIFICATE -> "certificate";
            case CONTRACT -> "contract";
            case NDA -> "nda";
            case ORDER -> "order";
            case RESIGNATION -> "resignation";
        };
    }

    private byte[] convertHtmlToPdf(String htmlContent) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(htmlContent, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        }
    }

    private String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    private String convertNumberToWords(BigDecimal amount) {
        return String.format("(%s)", amount.toString());
    }
}
