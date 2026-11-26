package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Product;
import java.sql.SQLException;
import java.util.List;

// Отдельный интерфейс доступа к справочнику по требованиям семестровой.
public interface ProductRepository {
    /**
     * Возвращает все записи справочника продуктов в порядке, пригодном для формы.
     */
    List<Product> findAll() throws SQLException;
}
