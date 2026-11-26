package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Product;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Читаем справочник курсором ResultSet и превращаем строки в объекты. ДЗ №4, раздел 2.2.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
public class JdbcProductRepository implements ProductRepository {
    private final Database database;
    private final String selectAll;

    /**
     * Запоминает объект Database и загружает SQL для чтения справочника продуктов.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public JdbcProductRepository(Database database) throws IOException {
        this.database = database;
        selectAll = Database.sql("products");
    }

    /**
     * Читает справочник продуктов через параметризуемый JDBC-объект и превращает каждую строку в Product.
     * try-with-resources закрывает курсор, запрос и соединение, даже если чтение завершается ошибкой.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    @Override
    public List<Product> findAll() throws SQLException {
        List<Product> result = new ArrayList<>();
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(selectAll);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new Product(rows.getInt("id"), rows.getString("name")));
            }
        }
        return result;
    }
}
