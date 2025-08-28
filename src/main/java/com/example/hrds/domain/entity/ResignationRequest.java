package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Entity
@Table(name = "resignation_requests")
@Data
@EqualsAndHashCode(callSuper = true)
public class ResignationRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "requested_date", nullable = false)
    private LocalDate requestedDate;

    private String reason;

    @Enumerated(EnumType.STRING)
    private ResignationStatus status = ResignationStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id")
    private FileStorage file;

    public enum ResignationStatus {
        DRAFT, ON_APPROVAL, APPROVED, REJECTED
    }
}
