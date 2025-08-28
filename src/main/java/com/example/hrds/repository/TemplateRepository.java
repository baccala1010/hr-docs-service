package com.example.hrds.repository;

import com.example.hrds.domain.entity.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TemplateRepository extends JpaRepository<Template, UUID> {

    List<Template> findByTypeAndIsActiveTrue(Template.TemplateType type);

    @Query("SELECT t FROM Template t WHERE t.type = :type AND t.isActive = true ORDER BY t.version DESC")
    List<Template> findActiveByTypeOrderByVersionDesc(@Param("type") Template.TemplateType type);

    @Query("SELECT t FROM Template t WHERE t.type = :type AND t.isActive = true AND t.version = " +
           "(SELECT MAX(t2.version) FROM Template t2 WHERE t2.type = :type AND t2.isActive = true)")
    Optional<Template> findLatestActiveByType(@Param("type") Template.TemplateType type);
}
