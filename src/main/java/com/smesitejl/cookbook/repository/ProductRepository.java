package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Product;
import java.sql.SQLException;
import java.util.List;

// Отдельный интерфейс доступа к справочнику по требованиям семестровой.
public interface ProductRepository {
    List<Product> findAll() throws SQLException;
}
