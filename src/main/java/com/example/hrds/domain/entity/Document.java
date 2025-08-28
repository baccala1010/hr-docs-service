package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "documents")
@Data
@EqualsAndHashCode(callSuper = true)
public class Document extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_version_id")
    private Template templateVersion;

    @Column(unique = true)
    private String number;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id")
    private FileStorage file;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> meta;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL)
    private List<Approval> approvals;

    public enum DocumentType {
        CERTIFICATE, CONTRACT, NDA, ORDER, RESIGNATION
    }

    public enum DocumentStatus {
        DRAFT, GENERATED, SIGNED, CANCELLED
    }
}
