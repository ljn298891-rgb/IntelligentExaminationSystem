package com.example.intelligentexaminationsystem;

import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepositorySmokeTest {

    private static final String TEST_SCHEMA = "intelligent_exam_system_repository_smoke";

    static {
        TestMySqlSchema.recreateAndMigrate(TEST_SCHEMA);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateRepositoryBeans() {
        assertThat(userRepository).isNotNull();
    }

    @DynamicPropertySource
    static void registerDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:mysql://localhost:3306/" + TEST_SCHEMA + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8");
        registry.add("spring.datasource.username", () -> "root");
        registry.add("spring.datasource.password", () -> "root_password");
    }

    @org.junit.jupiter.api.AfterAll
    static void dropSchema() {
        TestMySqlSchema.dropSchema(TEST_SCHEMA);
    }
}
