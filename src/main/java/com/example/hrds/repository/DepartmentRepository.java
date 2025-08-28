package com.example.hrds.repository;

import com.example.hrds.domain.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    Optional<Department> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL")
    List<Department> findRootDepartments();

    @Query("SELECT d FROM Department d WHERE d.parent.id = :parentId")
    List<Department> findByParentId(UUID parentId);
}
