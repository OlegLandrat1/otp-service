package com.otp.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.otp.security.JwtTokenProvider;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public abstract class ApiHandler implements HttpHandler {
    private static final Logger logger = LoggerFactory.getLogger(ApiHandler.class);
    protected final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            logger.info("Incoming request: {} {}", method, path);

            if ("OPTIONS".equals(method)) {
                handleCors(exchange);
                return;
            }

            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            String role = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                role = JwtTokenProvider.getRoleFromToken(token);
            }

            handleRequest(exchange, method, role);
        } catch (Exception e) {
            logger.error("Error handling request", e);
            sendError(exchange, 500, "Internal server error");
        }
    }

    protected abstract void handleRequest(HttpExchange exchange, String method, String role) throws Exception;

    protected String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        byte[] bytes = is.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    protected void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }

    protected void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        JsonObject response = new JsonObject();
        response.addProperty("error", message);
        sendResponse(exchange, statusCode, gson.toJson(response));
    }

    private void handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.sendResponseHeaders(204, -1);
    }
}
