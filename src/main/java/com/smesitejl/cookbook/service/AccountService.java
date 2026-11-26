package com.smesitejl.cookbook.service;

import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.repository.UserRepository;
import java.sql.SQLException;
import java.util.Locale;

// Проверку формы и операции с аккаунтом держим в сервисе, как в MVC из ДЗ №3.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
public class AccountService {
    private final UserRepository users;

    public AccountService(UserRepository users) {
        this.users = users;
    }

    public String validate(String email, String password, boolean registration) {
        if (email == null || email.length() > 150 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Введите корректный email.");
        }
        if (password == null || password.isBlank() || password.length() > 128) {
            throw new IllegalArgumentException("Введите пароль длиной до 128 символов.");
        }
        if (registration && password.length() < 8) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 8 символов.");
        }
        return email.toLowerCase(Locale.ROOT);
    }

    public boolean register(String email, String password) throws SQLException {
        return users.create(email, password);
    }

    public User login(String email, String password) throws SQLException {
        return users.findByCredentials(email, password);
    }
}
