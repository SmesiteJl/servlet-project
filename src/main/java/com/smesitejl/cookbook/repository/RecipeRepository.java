package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Recipe;
import java.sql.SQLException;
import java.util.List;

// Сервис видит операции над рецептами, а SQL остаётся в реализации репозитория.
public interface RecipeRepository {
    List<Recipe> findPublished() throws SQLException;
    List<Recipe> findAll() throws SQLException;
    List<Recipe> findByAuthor(int authorId) throws SQLException;
    Recipe findById(int id) throws SQLException;
    int create(String title, String instructions, int categoryId, int authorId, String status, List<Integer> products)
            throws SQLException;
    boolean update(int id, String title, String instructions, int categoryId, List<Integer> products)
            throws SQLException;
    boolean moderate(int id, int moderatorId, String status) throws SQLException;
    boolean delete(int id) throws SQLException;
}
