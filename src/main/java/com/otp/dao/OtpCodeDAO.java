package com.otp.dao;

import com.otp.model.OtpCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OtpCodeDAO {
    private static final Logger logger = LoggerFactory.getLogger(OtpCodeDAO.class);
    private final Connection connection;

    public OtpCodeDAO(Connection connection) {
        this.connection = connection;
    }

    public void createOtpCode(String operationId, String status) throws SQLException {
        String sql = "INSERT INTO otp_codes (operation_id, status) VALUES (?, ?::otp_status)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, UUID.fromString(operationId));
            stmt.setString(2, status);
            stmt.executeUpdate();
            logger.info("Создан OTP код для операции: {}", operationId);
        }
    }

    public OtpCode getOtpCodeByOperationId(String operationId) throws SQLException {
        String sql = "SELECT * FROM otp_codes WHERE operation_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, UUID.fromString(operationId));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                return new OtpCode(rs.getInt("id"), rs.getString("operation_id"),
                        rs.getString("status"), createdAt);
            }
        }
        return null;
    }

    public void updateOtpCodeStatus(String operationId, String status) throws SQLException {
        String sql = "UPDATE otp_codes SET status = ?::otp_status WHERE operation_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setObject(2, UUID.fromString(operationId));
            stmt.executeUpdate();
            logger.info("Обновленный статус OTP кода для операции {}: {}", operationId, status);
        }
    }

    public void deleteOtpCodesByUserId(int userId) throws SQLException {
        String sql = "DELETE FROM otp_codes WHERE operation_id IN " +
                "(SELECT operation_id FROM otp_codes LIMIT 1000)";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            logger.info("OTP код удален для юзера: {}", userId);
        }
    }

    public List<OtpCode> getExpiredCodes(int ttlSeconds) throws SQLException {
        List<OtpCode> expiredCodes = new ArrayList<>();
        String sql = "SELECT * FROM otp_codes WHERE status = 'ACTIVE' AND " +
                "EXTRACT(EPOCH FROM (NOW() - created_at)) > ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ttlSeconds);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                expiredCodes.add(new OtpCode(rs.getInt("id"), rs.getString("operation_id"),
                        rs.getString("status"), createdAt));
            }
        }
        return expiredCodes;
    }
}
