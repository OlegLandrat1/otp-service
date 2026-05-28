package com.otp.api;

import com.google.gson.JsonObject;
import com.otp.service.UserService;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class AuthHandler extends ApiHandler {
    private static final Logger logger = LoggerFactory.getLogger(AuthHandler.class);
    private final UserService userService;

    public AuthHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange, String method, String role) throws Exception {
        String path = exchange.getRequestURI().getPath();

        if ("/auth/register".equals(path) && "POST".equals(method)) {
            handleRegister(exchange);
        } else if ("/auth/login".equals(path) && "POST".equals(method)) {
            handleLogin(exchange);
        } else {
            sendError(exchange, 404, "Endpoint not found");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        try {
            String body = readBody(exchange);
            JsonObject request = gson.fromJson(body, JsonObject.class);

            String login = request.get("login").getAsString();
            String password = request.get("password").getAsString();
            String role = request.has("role") ? request.get("role").getAsString() : "пользователь";

            userService.registerUser(login, password, role);

            JsonObject response = new JsonObject();
            response.addProperty("message", "User registered successfully");
            sendResponse(exchange, 201, gson.toJson(response));

            logger.info("User registered: {}", login);
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            logger.error("Error registering user", e);
            sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        try {
            String body = readBody(exchange);
            JsonObject request = gson.fromJson(body, JsonObject.class);

            String login = request.get("login").getAsString();
            String password = request.get("password").getAsString();

            String token = userService.login(login, password);

            JsonObject response = new JsonObject();
            response.addProperty("token", token);
            response.addProperty("message", "Login successful");
            sendResponse(exchange, 200, gson.toJson(response));

            logger.info("User logged in: {}", login);
        } catch (IllegalArgumentException e) {
            sendError(exchange, 401, "Invalid login or password");
        } catch (Exception e) {
            logger.error("Error logging in", e);
            sendError(exchange, 500, "Internal server error");
        }
    }
}
