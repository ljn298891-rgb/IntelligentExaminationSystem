package com.example.intelligentexaminationsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

@SpringBootTest
class IntelligentExaminationSystemApplicationTests {

    private static final String TEST_SCHEMA = "intelligent_exam_system_task2_smoke";

    static {
        recreateSchema();
    }

    @Test
    void contextLoads() {
    }

    @DynamicPropertySource
    static void registerDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:mysql://localhost:3306/" + TEST_SCHEMA + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8");
        registry.add("spring.datasource.username", () -> "root");
        registry.add("spring.datasource.password", () -> "root_password");
    }

    @org.junit.jupiter.api.AfterAll
    static void dropSchema() {
        executeAdminSql("DROP DATABASE IF EXISTS `" + TEST_SCHEMA + "`");
    }

    private static void recreateSchema() {
        executeAdminSql("DROP DATABASE IF EXISTS `" + TEST_SCHEMA + "`");
        executeAdminSql("CREATE DATABASE `" + TEST_SCHEMA + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
    }

    private static void executeAdminSql(String sql) {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8",
                "root",
                "root_password");
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to manage test schema " + TEST_SCHEMA, exception);
        }
    }

}
