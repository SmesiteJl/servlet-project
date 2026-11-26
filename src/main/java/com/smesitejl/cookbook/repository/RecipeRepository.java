package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Recipe;
import java.sql.SQLException;
import java.util.List;

// Сервис видит операции над рецептами, а SQL остаётся в реализации репозитория.
public interface RecipeRepository {
    /**
     * Читает каталог опубликованных рецептов вместе с их продуктами.
     */
    List<Recipe> findPublished() throws SQLException;
    /**
     * Читает рецепты любых статусов для администратора.
     */
    List<Recipe> findAll() throws SQLException;
    /**
     * Читает рецепты конкретного автора, включая ожидающие проверки и отклонённые.
     */
    List<Recipe> findByAuthor(int authorId) throws SQLException;
    /**
     * Читает рецепт вместе с продуктами или возвращает null, если id не найден.
     */
    Recipe findById(int id) throws SQLException;
    /**
     * Сохраняет рецепт и выбранные продукты, возвращает новый id.
     */
    int create(String title, String instructions, int categoryId, int authorId, String status, List<Integer> products)
            throws SQLException;
    /**
     * Заменяет редактируемые поля и связи с продуктами. Возвращает false при отсутствующем id.
     */
    boolean update(int id, String title, String instructions, int categoryId, List<Integer> products)
            throws SQLException;
    /**
     * Записывает решение и id модератора только для ещё не обработанного рецепта.
     */
    boolean moderate(int id, int moderatorId, String status) throws SQLException;
    /**
     * Удаляет рецепт по id, возвращает true при удалении строки.
     */
    boolean delete(int id) throws SQLException;
}
