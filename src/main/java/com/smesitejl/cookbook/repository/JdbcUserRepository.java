package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.User;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// DAO и PreparedStatement из демонстрации: https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s (2:26:16).
public class JdbcUserRepository implements UserRepository {
    private final Database database;
    private final String register;
    private final String login;

    /**
     * Запоминает настройки подключения и читает SQL регистрации и входа один раз при создании DAO.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public JdbcUserRepository(Database database) throws IOException {
        this.database = database;
        register = Database.sql("register");
        login = Database.sql("login");
    }

    /**
     * Подставляет email и пароль параметрами JDBC. PostgreSQL вычисляет MD5 и сохраняет только результат.
     * Ограничение UNIQUE и код SQLSTATE 23505 позволяют сообщить, что такой email уже есть, даже при одновременных запросах.
     * Видео, хеш пароля в SQL (2:57:08–2:57:49): https://www.youtube.com/watch?v=IStRiOTzFjc&t=10628s
     */
    @Override
    public boolean create(String email, String password) throws SQLException {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(register)) {
            statement.setString(1, email);
            statement.setString(2, password);
            // Один запрос одновременно проверяет уникальность и регистрирует пользователя.
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            // PostgreSQL сообщает нарушение UNIQUE, в том числе при одновременной регистрации.
            if ("23505".equals(e.getSQLState())) {
                return false;
            }
            throw e;
        }
    }

    /**
     * Передаёт email и пароль как два параметра SELECT. Условие WHERE сравнивает хеш введённого пароля с хешем из таблицы.
     * При совпадении создаёт User без пароля или хеша, при отсутствии строки возвращает null.
     * Видео, хеш пароля в SQL (2:57:08–2:57:49): https://www.youtube.com/watch?v=IStRiOTzFjc&t=10628s
     */
    @Override
    public User findByCredentials(String email, String password) throws SQLException {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(login)) {
            statement.setString(1, email);
            statement.setString(2, password);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return new User(rows.getInt("id"), rows.getString("email"), rows.getString("role"));
                }
                return null;
            }
        }
    }
}
