package com.otp.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.otp.model.User;
import com.otp.service.AdminService;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class AdminHandler extends ApiHandler {
    private static final Logger logger = LoggerFactory.getLogger(AdminHandler.class);
    private final AdminService adminService;

    public AdminHandler(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange, String method, String role) throws Exception {
        if (role == null || !"администратор".equalsIgnoreCase(role)) {
            sendError(exchange, 403, "Access denied. Admin role required");
            return;
        }

        String path = exchange.getRequestURI().getPath();

        if ("/admin/otp-config".equals(path) && "PUT".equals(method)) {
            handleUpdateOtpConfig(exchange);
        } else if ("/admin/users".equals(path) && "GET".equals(method)) {
            handleGetAllUsers(exchange);
        } else if (path.startsWith("/admin/users/") && "DELETE".equals(method)) {
            handleDeleteUser(exchange, path);
        } else {
            sendError(exchange, 404, "Endpoint not found");
        }
    }

    private void handleUpdateOtpConfig(HttpExchange exchange) throws IOException {
        try {
            String body = readBody(exchange);
            JsonObject request = gson.fromJson(body, JsonObject.class);

            int ttlSeconds = request.get("otp_ttl_seconds").getAsInt();
            int length = request.get("otp_length").getAsInt();

            adminService.updateOtpConfig(ttlSeconds, length);

            JsonObject response = new JsonObject();
            response.addProperty("message", "OTP config updated successfully");
            sendResponse(exchange, 200, gson.toJson(response));

            logger.info("OTP config updated: TTL={}s, Length={}", ttlSeconds, length);
        } catch (Exception e) {
            logger.error("Error updating OTP config", e);
            sendError(exchange, 400, "Invalid request");
        }
    }

    private void handleGetAllUsers(HttpExchange exchange) throws IOException {
        try {
            List<User> users = adminService.getAllUsers();

            JsonArray jsonUsers = new JsonArray();
            for (User user : users) {
                JsonObject userObj = new JsonObject();
                userObj.addProperty("id", user.getId());
                userObj.addProperty("login", user.getLogin());
                userObj.addProperty("role", user.getRole());
                jsonUsers.add(userObj);
            }

            sendResponse(exchange, 200, gson.toJson(jsonUsers));

            logger.info("Retrieved {} users", users.size());
        } catch (Exception e) {
            logger.error("Error retrieving users", e);
            sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleDeleteUser(HttpExchange exchange, String path) throws IOException {
        try {
            String[] parts = path.split("/");
            int userId = Integer.parseInt(parts[3]);

            adminService.deleteUser(userId);

            JsonObject response = new JsonObject();
            response.addProperty("message", "User deleted successfully");
            sendResponse(exchange, 200, gson.toJson(response));

            logger.info("User deleted: {}", userId);
        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Invalid user ID");
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            sendError(exchange, 500, "Internal server error");
        }
    }
}
