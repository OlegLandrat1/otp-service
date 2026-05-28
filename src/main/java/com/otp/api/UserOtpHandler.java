package com.otp.api;

import com.google.gson.JsonObject;
import com.otp.security.JwtTokenProvider;
import com.otp.service.OtpService;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class UserOtpHandler extends ApiHandler {
    private static final Logger logger = LoggerFactory.getLogger(UserOtpHandler.class);
    private final OtpService otpService;

    public UserOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange, String method, String role) throws Exception {
        if (role == null || !("пользователь".equalsIgnoreCase(role) || "администратор".equalsIgnoreCase(role))) {
            sendError(exchange, 403, "Unauthorized");
            return;
        }

        String path = exchange.getRequestURI().getPath();

        if ("/otp/generate".equals(path) && "POST".equals(method)) {
            handleGenerateOtp(exchange);
        } else if ("/otp/validate".equals(path) && "POST".equals(method)) {
            handleValidateOtp(exchange);
        } else {
            sendError(exchange, 404, "Endpoint not found");
        }
    }

    private void handleGenerateOtp(HttpExchange exchange) throws IOException {
        try {
            String body = readBody(exchange);
            JsonObject request = gson.fromJson(body, JsonObject.class);

            String channel = request.get("channel").getAsString();
            String destination = request.get("destination").getAsString();

            String operationId = otpService.generateOtpCode(channel, destination);

            JsonObject response = new JsonObject();
            response.addProperty("operation_id", operationId);
            response.addProperty("message", "OTP code sent");
            sendResponse(exchange, 200, gson.toJson(response));

            logger.info("OTP generated and sent via {}", channel);
        } catch (Exception e) {
            logger.error("Error generating OTP", e);
            sendError(exchange, 500, "Failed to generate OTP");
        }
    }

    private void handleValidateOtp(HttpExchange exchange) throws IOException {
        try {
            String body = readBody(exchange);
            JsonObject request = gson.fromJson(body, JsonObject.class);

            String operationId = request.get("operation_id").getAsString();
            String code = request.get("code").getAsString();

            boolean valid = otpService.validateOtpCode(operationId, code);

            JsonObject response = new JsonObject();
            response.addProperty("valid", valid);
            if (valid) {
                response.addProperty("message", "OTP code is valid");
            } else {
                response.addProperty("message", "OTP code is invalid or expired");
            }
            sendResponse(exchange, 200, gson.toJson(response));

            logger.info("OTP validation result: {}", valid);
        } catch (Exception e) {
            logger.error("Error validating OTP", e);
            sendError(exchange, 500, "Failed to validate OTP");
        }
    }
}
