package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "templates")
@Data
@EqualsAndHashCode(callSuper = true)
public class Template extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TemplateType type;

    @Enumerated(EnumType.STRING)
    private TemplateEngine engine = TemplateEngine.HTML;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> placeholders;

    private Integer version = 1;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    public enum TemplateType {
        CERTIFICATE, CONTRACT, NDA, ORDER, RESIGNATION
    }

    public enum TemplateEngine {
        HTML, DOCX
    }
}
