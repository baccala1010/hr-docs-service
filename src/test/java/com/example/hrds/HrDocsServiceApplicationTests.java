package com.example.hrds;

import com.example.hrds.domain.entity.Department;
import com.example.hrds.domain.entity.Position;
import com.example.hrds.domain.entity.User;
import com.example.hrds.repository.DepartmentRepository;
import com.example.hrds.repository.PositionRepository;
import com.example.hrds.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HrDocsServiceApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Test
    void contextLoads() {
        assertThat(userRepository).isNotNull();
        assertThat(departmentRepository).isNotNull();
        assertThat(positionRepository).isNotNull();
    }

    @Test
    void shouldLoadDefaultDataFromMigrations() {

        User admin = userRepository.findByUsername("admin").orElse(null);
        assertThat(admin).isNotNull();
        assertThat(admin.getEmail()).isEqualTo("admin@company.com");
        assertThat(admin.getIsActive()).isTrue();

        assertThat(departmentRepository.count()).isGreaterThan(0);
        Department itDept = departmentRepository.findByCode("IT").orElse(null);
        assertThat(itDept).isNotNull();
        assertThat(itDept.getName()).isEqualTo("IT Department");

        assertThat(positionRepository.count()).isGreaterThan(0);
        Position devPosition = positionRepository.findByCode("DEV").orElse(null);
        assertThat(devPosition).isNotNull();
        assertThat(devPosition.getName()).isEqualTo("Software Developer");
    }

    @Test
    void shouldHaveCorrectDatabaseSchema() {
        assertThat(userRepository.findAll()).isNotEmpty();
        assertThat(departmentRepository.findAll()).isNotEmpty();
        assertThat(positionRepository.findAll()).isNotEmpty();
    }
}
