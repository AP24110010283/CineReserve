package service;

import database.UserDAO;
import model.User;
import util.ValidationUtil;

import java.sql.SQLException;

/**
 * Service managing user authentication, sessions, and registration business rules.
 */
public class AuthService {

    private static AuthService instance;
    private final UserDAO userDAO;
    private User currentUser;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User login(String usernameOrEmail, String password) throws SQLException, IllegalArgumentException {
        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Username or email cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        User user = userDAO.authenticate(usernameOrEmail.trim(), password);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username/email or password.");
        }

        this.currentUser = user;
        return user;
    }

    public User register(String fullName, String username, String email, String password, String confirmPassword)
            throws SQLException, IllegalArgumentException {

        if (!ValidationUtil.isValidName(fullName)) {
            throw new IllegalArgumentException("Please enter a valid full name (at least 2 characters).");
        }
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-20 characters alphanumeric (letters, numbers, underscores).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        if (userDAO.isUsernameTaken(username.trim())) {
            throw new IllegalArgumentException("Username '" + username.trim() + "' is already taken.");
        }
        if (userDAO.isEmailTaken(email.trim())) {
            throw new IllegalArgumentException("Email '" + email.trim() + "' is already registered.");
        }

        User newUser = userDAO.createUser(fullName.trim(), username.trim(), email.trim(), password, "CUSTOMER");
        if (newUser != null) {
            this.currentUser = newUser;
        }
        return newUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}

