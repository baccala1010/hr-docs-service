package com.example.hrds.controller;

import com.example.hrds.domain.entity.Department;
import com.example.hrds.domain.entity.Position;
import com.example.hrds.service.DepartmentService;
import com.example.hrds.service.PositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Directories", description = "Department and Position management APIs")
public class DirectoryController {

    private final DepartmentService departmentService;
    private final PositionService positionService;

    @Operation(summary = "Get all departments")
    @GetMapping("/departments")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER')")
    public ResponseEntity<List<Department>> getDepartments() {
        List<Department> departments = departmentService.findAll();
        return ResponseEntity.ok(departments);
    }

    @Operation(summary = "Create department")
    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Department> createDepartment(@RequestBody Department department) {
        Department created = departmentService.create(department);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "Get all positions")
    @GetMapping("/positions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('MANAGER')")
    public ResponseEntity<List<Position>> getPositions() {
        List<Position> positions = positionService.findAll();
        return ResponseEntity.ok(positions);
    }

    @Operation(summary = "Create position")
    @PostMapping("/positions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Position> createPosition(@RequestBody Position position) {
        Position created = positionService.create(position);
        return ResponseEntity.ok(created);
    }
}
