package com.example.intelligentexaminationsystem;

import org.flywaydb.core.Flyway;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

final class TestMySqlSchema {

    private static final String MYSQL_ADMIN_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8";
    private static final String MYSQL_OPTIONS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8";

    private TestMySqlSchema() {
    }

    static void recreateAndMigrate(String schemaName) {
        recreateSchema(schemaName);
        migrateSchema(schemaName);
    }

    static void dropSchema(String schemaName) {
        executeAdminSql("DROP DATABASE IF EXISTS `" + schemaName + "`");
    }

    private static void recreateSchema(String schemaName) {
        executeAdminSql("DROP DATABASE IF EXISTS `" + schemaName + "`");
        executeAdminSql("CREATE DATABASE `" + schemaName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
    }

    private static void migrateSchema(String schemaName) {
        Flyway.configure()
                .dataSource("jdbc:mysql://localhost:3306/" + schemaName + MYSQL_OPTIONS, "root", "root_password")
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }

    private static void executeAdminSql(String sql) {
        try (Connection connection = DriverManager.getConnection(MYSQL_ADMIN_URL, "root", "root_password");
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to manage test schema", exception);
        }
    }
}
