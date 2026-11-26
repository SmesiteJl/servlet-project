package com.smesitejl.cookbook.service;

import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.repository.UserRepository;
import java.sql.SQLException;
import java.util.Locale;

// Проверку формы и операции с аккаунтом держим в сервисе, как в MVC из ДЗ №3.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
public class AccountService {
    private final UserRepository users;

    /**
     * Принимает репозиторий аккаунтов. Сервис работает через его интерфейс и отвечает за проверку данных формы.
     * ДЗ №2, отдельные классы сервисов: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework2/README.md
     */
    public AccountService(UserRepository users) {
        this.users = users;
    }

    /**
     * Проверяет формат и длину email, наличие и длину пароля. При регистрации требуется от 8 символов.
     * Возвращает email в нижнем регистре, чтобы вход и регистрация использовали одинаковое значение.
     * ДЗ №1, базовые HTML-формы: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework1/README.md#L13-L20
     */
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

    /**
     * Передаёт нормализованный email и пароль в репозиторий. Возвращает false, если email уже занят.
     * ДЗ №4, ограничения и связи: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L40-L46
     */
    public boolean register(String email, String password) throws SQLException {
        return users.create(email, password);
    }

    /**
     * Ищет аккаунт с указанным email и подходящим хешем пароля. При несовпадении возвращает null.
     * Видео, хеш пароля в SQL (2:57:08–2:57:49): https://www.youtube.com/watch?v=IStRiOTzFjc&t=10628s
     */
    public User login(String email, String password) throws SQLException {
        return users.findByCredentials(email, password);
    }
}
