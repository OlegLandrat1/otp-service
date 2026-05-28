package com.otp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class TelegramNotificationService implements NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(TelegramNotificationService.class);
    private final String telegramApiUrl;
    private final String chatId;

    public TelegramNotificationService() {
        Properties config = loadConfig();
        this.telegramApiUrl = config.getProperty("telegram.api_url");
        this.chatId = config.getProperty("telegram.chat_id");
    }

    private Properties loadConfig() {
        try {
            Properties props = new Properties();
            props.load(TelegramNotificationService.class.getClassLoader()
                    .getResourceAsStream("telegram.properties"));
            return props;
        } catch (Exception e) {
            logger.error("Failed to load Telegram configuration", e);
            throw new RuntimeException("Failed to load Telegram configuration", e);
        }
    }

    @Override
    public void sendCode(String destination, String code) {
        String message = String.format("%s, your confirmation code is: %s", destination, code);
        String url = String.format("%s?chat_id=%s&text.txt=%s",
                telegramApiUrl,
                chatId,
                urlEncode(message));

        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        HttpClient httpClient = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            if (statusCode != 200) {
                logger.error("Telegram API error. Status code: {}", statusCode);
            } else {
                logger.info("Telegram message sent successfully");
            }
        } catch (InterruptedException e) {
            logger.error("Error sending Telegram message: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            logger.error("Error sending Telegram message: {}", e.getMessage(), e);
        }
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
