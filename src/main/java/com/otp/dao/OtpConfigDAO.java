package com.otp.dao;

import com.otp.model.OtpConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class OtpConfigDAO {
    private static final Logger logger = LoggerFactory.getLogger(OtpConfigDAO.class);
    private final Connection connection;

    public OtpConfigDAO(Connection connection) {
        this.connection = connection;
    }

    public void saveConfig(OtpConfig config) throws SQLException {
        String sql = "DELETE FROM otp_config; INSERT INTO otp_config (otp_ttl_seconds, otp_length) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, config.getOtpTtlSeconds());
            stmt.setInt(2, config.getOtpLength());
            stmt.execute();
            logger.info("Конфигурация OTP обновлена: TTL={}s, Length={}", config.getOtpTtlSeconds(), config.getOtpLength());
        }
    }

    public OtpConfig getConfig() throws SQLException {
        String sql = "SELECT * FROM otp_config LIMIT 1";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return new OtpConfig(rs.getInt("otp_ttl_seconds"), rs.getInt("otp_length"));
            }
        }
        return new OtpConfig(300, 6);
    }
}
