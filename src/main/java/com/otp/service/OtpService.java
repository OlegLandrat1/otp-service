package com.otp.service;

import com.otp.dao.OtpCodeDAO;
import com.otp.dao.OtpConfigDAO;
import com.otp.model.OtpCode;
import com.otp.model.OtpConfig;
import com.otp.notification.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Random;
import java.util.UUID;

public class OtpService {
    private static final Logger logger = LoggerFactory.getLogger(OtpService.class);
    private final OtpCodeDAO otpCodeDAO;
    private final OtpConfigDAO otpConfigDAO;

    public OtpService(OtpCodeDAO otpCodeDAO, OtpConfigDAO otpConfigDAO) {
        this.otpCodeDAO = otpCodeDAO;
        this.otpConfigDAO = otpConfigDAO;
    }

    public String generateOtpCode(String channel, String destination) throws SQLException {
        OtpConfig config = otpConfigDAO.getConfig();
        String code = generateRandomCode(config.getOtpLength());
        String operationId = UUID.randomUUID().toString();

        otpCodeDAO.createOtpCode(operationId, "ACTIVE");

        sendCodeByChannel(channel, destination, code);

        logger.info("OTP code generated and sent via {} to {}", channel, destination);
        return operationId;
    }

    public boolean validateOtpCode(String operationId, String providedCode) throws SQLException {
        OtpCode otpCode = otpCodeDAO.getOtpCodeByOperationId(operationId);

        if (otpCode == null) {
            logger.warn("OTP code not found for operation: {}", operationId);
            return false;
        }

        if ("USED".equals(otpCode.getStatus())) {
            logger.warn("OTP code already used for operation: {}", operationId);
            return false;
        }

        if ("EXPIRED".equals(otpCode.getStatus())) {
            logger.warn("OTP code expired for operation: {}", operationId);
            return false;
        }

        OtpConfig config = otpConfigDAO.getConfig();
        long ageInSeconds = (System.currentTimeMillis() - otpCode.getCreatedAt()
                .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()) / 1000;

        if (ageInSeconds > config.getOtpTtlSeconds()) {
            otpCodeDAO.updateOtpCodeStatus(operationId, "EXPIRED");
            logger.warn("OTP code expired by time for operation: {}", operationId);
            return false;
        }

        otpCodeDAO.updateOtpCodeStatus(operationId, "USED");
        logger.info("OTP code validated successfully for operation: {}", operationId);
        return true;
    }

    public void markExpiredCodes() throws SQLException {
        OtpConfig config = otpConfigDAO.getConfig();
        for (OtpCode expiredCode : otpCodeDAO.getExpiredCodes(config.getOtpTtlSeconds())) {
            otpCodeDAO.updateOtpCodeStatus(expiredCode.getOperationId(), "EXPIRED");
            logger.info("Marked OTP code as expired: {}", expiredCode.getOperationId());
        }
    }

    private String generateRandomCode(int length) {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    private void sendCodeByChannel(String channel, String destination, String code) {
        NotificationService service;

        switch (channel.toLowerCase()) {
            case "email":
                service = new EmailNotificationService();
                break;
            case "sms":
                service = new SmsNotificationService();
                break;
            case "telegram":
                service = new TelegramNotificationService();
                break;
            case "file":
                service = new FileNotificationService();
                break;
            default:
                logger.warn("Unknown notification channel: {}", channel);
                return;
        }

        service.sendCode(destination, code);
    }
}
