package com.otp.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    public static void createTables(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            logger.info("Создание таблиц БД...");

            // Создание типа перечисления для статусов OTP
            String createEnumType = "CREATE TYPE IF NOT EXISTS otp_status AS ENUM ('ACTIVE', 'EXPIRED', 'USED')";
            statement.execute(createEnumType);

            // Таблица "Пользователи"
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id SERIAL PRIMARY KEY, " +
                    "login VARCHAR(50) UNIQUE NOT NULL, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(50) NOT NULL" +
                    ")";
            statement.execute(createUsersTable);

            // Таблица "Конфигурация OTP-кода"
            String createOtpConfigTable = "CREATE TABLE IF NOT EXISTS otp_config (" +
                    "id SERIAL PRIMARY KEY, " +
                    "otp_ttl_seconds INTEGER NOT NULL, " +
                    "otp_length INTEGER NOT NULL, " +
                    "CHECK (id = 1)" +
                    ")";
            statement.execute(createOtpConfigTable);

            // Таблица "OTP-коды"
            String createOtpCodesTable = "CREATE TABLE IF NOT EXISTS otp_codes (" +
                    "id SERIAL PRIMARY KEY, " +
                    "operation_id UUID NOT NULL UNIQUE, " +
                    "status otp_status NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            statement.execute(createOtpCodesTable);

            logger.info("Таблицы БД созданы");
        }
    }
}
