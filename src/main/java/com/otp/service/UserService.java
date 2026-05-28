package com.otp.service;

import com.otp.dao.UserDAO;
import com.otp.model.User;
import com.otp.security.JwtTokenProvider;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public void registerUser(String login, String password, String role) throws SQLException {
        if ("администратор".equalsIgnoreCase(role) && userDAO.isAdminExists()) {
            logger.warn("Attempt to register second admin. Registration denied");
            throw new IllegalArgumentException("Admin already exists");
        }

        User existing = userDAO.getUserByLogin(login);
        if (existing != null) {
            logger.warn("User already exists: {}", login);
            throw new IllegalArgumentException("User already exists");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(login, passwordHash, role);
        userDAO.createUser(user);

        logger.info("User registered successfully: {} with role: {}", login, role);
    }

    public String login(String login, String password) throws SQLException {
        User user = userDAO.getUserByLogin(login);
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            logger.warn("Failed login attempt for user: {}", login);
            throw new IllegalArgumentException("Invalid login or password");
        }

        String token = JwtTokenProvider.generateToken(user.getId(), user.getLogin(), user.getRole());
        logger.info("User logged in successfully: {}", login);
        return token;
    }

    public User getUserByLogin(String login) throws SQLException {
        return userDAO.getUserByLogin(login);
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    public void deleteUser(int userId) throws SQLException {
        userDAO.deleteUser(userId);
        logger.info("User deleted with id: {}", userId);
    }
}
