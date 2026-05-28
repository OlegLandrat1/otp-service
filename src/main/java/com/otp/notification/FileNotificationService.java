package com.otp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileNotificationService implements NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(FileNotificationService.class);
    private static final String FILE_PATH = "otp_codes.txt";

    @Override
    public void sendCode(String destination, String code) {
        try {
            Files.createDirectories(Paths.get("."));
            try (FileWriter writer = new FileWriter(FILE_PATH, true)) {
                String timestamp = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String record = String.format("[%s] Destination: %s, Code: %s%n", timestamp, destination, code);
                writer.write(record);
            }
            logger.info("OTP code saved to file for destination: {}", destination);
        } catch (IOException e) {
            logger.error("Failed to save OTP code to file: {}", e.getMessage(), e);
        }
    }
}
