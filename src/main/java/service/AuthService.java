package service;

import dao.UserDao;
import model.Role;
import model.User;
import password.HashPassword;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }

        User user = userDao.findByUsername(username.trim());

        if (user != null && HashPassword.checkPassword(password, user.password())) {
            return user;
        }
        return null;
    }

    public boolean register(String username, String password, String fullName, String email) {
        if (username == null || username.isBlank() ||
                password == null || password.length() < 4 ||
                fullName == null || fullName.isBlank()) {
            return false;
        }

        if (userDao.findByUsername(username.trim()) != null) {
            return false;
        }

        String hash = HashPassword.hash(password);

        User newUser = new User(0, username.trim(), hash, fullName.trim(), email, Role.USER);

        return userDao.save(newUser);
    }
}