package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.User;
import java.sql.SQLException;

// Интерфейс отделяет проверку учётной записи от способа хранения, как требует семестровая.
public interface UserRepository {
    /**
     * Регистрирует обычного пользователя. Возвращает false, если email уже занят.
     */
    boolean create(String email, String password) throws SQLException;
    /**
     * Возвращает аккаунт при верных данных или null, если вход не подтверждён.
     */
    User findByCredentials(String email, String password) throws SQLException;
}
