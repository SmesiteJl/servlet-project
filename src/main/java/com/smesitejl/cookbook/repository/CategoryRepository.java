package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Category;
import java.sql.SQLException;
import java.util.List;

// Отдельный интерфейс доступа к справочнику по требованиям семестровой.
public interface CategoryRepository {
    List<Category> findAll() throws SQLException;
}
