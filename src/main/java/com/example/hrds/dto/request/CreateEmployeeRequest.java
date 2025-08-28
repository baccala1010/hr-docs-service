package com.example.hrds.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Email;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateEmployeeRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String iin;

    @Email(message = "Invalid email format")
    private String email;

    private String phone;

    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    @NotNull(message = "Employed date is required")
    private LocalDate employedAt;

    @NotNull(message = "Department is required")
    private UUID departmentId;

    @NotNull(message = "Position is required")
    private UUID positionId;

    private String grade;

    private String employmentType = "FULL";

    private BigDecimal salaryBase;

    private String salaryCurrency = "KZT";

    private String workSchedule;

    private UUID managerId;
}
