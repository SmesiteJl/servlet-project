package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Category;
import java.sql.SQLException;
import java.util.List;

// Отдельный интерфейс доступа к справочнику по требованиям семестровой.
public interface CategoryRepository {
    /**
     * Возвращает все записи справочника категорий в порядке, пригодном для формы.
     */
    List<Category> findAll() throws SQLException;
}
