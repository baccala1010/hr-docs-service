package com.example.hrds.repository;

import com.example.hrds.domain.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {

    Optional<Employee> findByIin(String iin);

    Optional<Employee> findByEmail(String email);

    @Query("SELECT e FROM Employee e WHERE e.department.id = :departmentId")
    List<Employee> findByDepartmentId(@Param("departmentId") UUID departmentId);

    @Query("SELECT e FROM Employee e WHERE e.manager.id = :managerId")
    List<Employee> findByManagerId(@Param("managerId") UUID managerId);

    @Query("SELECT e FROM Employee e WHERE " +
           "(:query IS NULL OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:departmentId IS NULL OR e.department.id = :departmentId) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Employee> findByFilters(@Param("query") String query,
                                @Param("departmentId") UUID departmentId,
                                @Param("status") Employee.EmployeeStatus status,
                                Pageable pageable);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department JOIN FETCH e.position WHERE e.id = :id")
    Optional<Employee> findByIdWithDetails(@Param("id") UUID id);
}
