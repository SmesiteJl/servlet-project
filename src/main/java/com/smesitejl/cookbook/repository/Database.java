package com.smesitejl.cookbook.repository;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// ДЗ №4, раздел 2.2. Один объект знает настройки БД, каждое обращение открывает своё соединение.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
public class Database {
    private final Properties properties = new Properties();

    /**
     * Читает настройки из файла по системному свойству cookbook.config и проверяет URL и имя пользователя.
     * Затем регистрирует драйвер JDBC. Соединение будет открыто позже, при вызове open().
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public Database() throws IOException, ClassNotFoundException {
        String path = System.getProperty("cookbook.config");
        if (path == null || path.isBlank()) {
            throw new IOException("Укажите путь к конфигурации через -Dcookbook.config");
        }

        try (InputStream input = new FileInputStream(path)) {
            properties.load(input);
        }
        if (properties.getProperty("db.url", "").isBlank() || properties.getProperty("db.user", "").isBlank()) {
            throw new IOException("В конфигурации требуются db.url и db.user");
        }
        // Драйвер из WAR доступен приложению через его загрузчик классов.
        // Загрузка JDBC-драйвера показана в записи: https://www.youtube.com/watch?v=IStRiOTzFjc&t=7695s (2:08:15).
        Class.forName("org.postgresql.Driver");
    }

    /**
     * Открывает отдельное соединение по заданным настройкам. Вызывающий репозиторий закрывает его через try-with-resources.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public Connection open() throws SQLException {
        return DriverManager.getConnection(properties.getProperty("db.url"), properties.getProperty("db.user"),
                properties.getProperty("db.password", ""));
    }

    // Читаем SQL из ресурсов при создании DAO. ДЗ №1 показывает I/O, UTF-8 и закрытие потоков.
    // https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework1/README.md#L47-L50
    /**
     * Загружает внутренний SQL-файл из ресурсов WAR и декодирует его в UTF-8.
     * Имя запроса выбирается в Java-коде. При отсутствии ресурса ошибка возникает при инициализации приложения.
     * ДЗ №1, Java I/O, UTF-8 и try-with-resources: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework1/README.md#L47-L50
     */
    public static String sql(String name) throws IOException {
        try (InputStream input = Database.class.getResourceAsStream("/sql/" + name + ".sql")) {
            if (input == null) {
                throw new IOException("Не найден запрос " + name);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
