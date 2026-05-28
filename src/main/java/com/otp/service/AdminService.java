package com.otp.service;

import com.otp.dao.OtpCodeDAO;
import com.otp.dao.OtpConfigDAO;
import com.otp.dao.UserDAO;
import com.otp.model.OtpConfig;
import com.otp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    private final OtpConfigDAO otpConfigDAO;
    private final UserDAO userDAO;
    private final OtpCodeDAO otpCodeDAO;

    public AdminService(OtpConfigDAO otpConfigDAO, UserDAO userDAO, OtpCodeDAO otpCodeDAO) {
        this.otpConfigDAO = otpConfigDAO;
        this.userDAO = userDAO;
        this.otpCodeDAO = otpCodeDAO;
    }

    public void updateOtpConfig(int ttlSeconds, int length) throws SQLException {
        if (ttlSeconds <= 0 || length <= 0) {
            logger.warn("Invalid OTP config values: TTL={}, Length={}", ttlSeconds, length);
            throw new IllegalArgumentException("TTL and length must be positive");
        }
        OtpConfig config = new OtpConfig(ttlSeconds, length);
        otpConfigDAO.saveConfig(config);
        logger.info("OTP config updated: TTL={}s, Length={}", ttlSeconds, length);
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    public void deleteUser(int userId) throws SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            logger.warn("User not found with id: {}", userId);
            throw new IllegalArgumentException("User not found");
        }
        otpCodeDAO.deleteOtpCodesByUserId(userId);
        userDAO.deleteUser(userId);
        logger.info("User and related OTP codes deleted: {}", userId);
    }
}
