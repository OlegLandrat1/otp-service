package com.otp;

import com.otp.api.AdminHandler;
import com.otp.api.AuthHandler;
import com.otp.api.UserOtpHandler;
import com.otp.dao.*;
import com.otp.service.AdminService;
import com.otp.service.OtpService;
import com.otp.service.UserService;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Application {
    private static final Logger logger = LoggerFactory.getLogger(Application.class);
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/otp_service";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "password";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try {
            logger.info("Starting OTP Service...");

            Connection connection = getDatabase();
            DatabaseInitializer.createTables(connection);

            UserDAO userDAO = new UserDAO(connection);
            OtpConfigDAO otpConfigDAO = new OtpConfigDAO(connection);
            OtpCodeDAO otpCodeDAO = new OtpCodeDAO(connection);

            UserService userService = new UserService(userDAO);
            OtpService otpService = new OtpService(otpCodeDAO, otpConfigDAO);
            AdminService adminService = new AdminService(otpConfigDAO, userDAO, otpCodeDAO);

            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

            server.createContext("/auth", new AuthHandler(userService));
            server.createContext("/otp", new UserOtpHandler(otpService));
            server.createContext("/admin", new AdminHandler(adminService));

            server.setExecutor(null);
            server.start();

            logger.info("OTP Service started on port {}", PORT);
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            System.exit(1);
        }
    }

    private static Connection getDatabase() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
