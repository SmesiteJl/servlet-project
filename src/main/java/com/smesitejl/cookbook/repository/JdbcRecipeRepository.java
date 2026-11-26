package com.smesitejl.cookbook.repository;

import com.smesitejl.cookbook.model.Product;
import com.smesitejl.cookbook.model.Recipe;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// JDBC, PreparedStatement и транзакции из ДЗ №4, разделы 2.2–2.3.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L86
public class JdbcRecipeRepository implements RecipeRepository {
    private final Database database;
    private final String published;
    private final String all;
    private final String mine;
    private final String byId;
    private final String create;
    private final String update;
    private final String addProduct;
    private final String clearProducts;
    private final String moderate;
    private final String delete;

    /**
     * Читает общий SELECT и его фиксированные окончания для каталога, админки, автора и отдельной карточки.
     * Также загружает SQL для вставки, обновления, продуктов, модерации и удаления. Значения формы будут связаны через JDBC-параметры.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public JdbcRecipeRepository(Database database) throws IOException {
        this.database = database;
        String select = Database.sql("recipe-select");
        published = select + Database.sql("published");
        all = select + Database.sql("all");
        mine = select + Database.sql("mine");
        byId = select + Database.sql("by-id");
        create = Database.sql("create");
        update = Database.sql("update");
        addProduct = Database.sql("add-product");
        clearProducts = Database.sql("clear-products");
        moderate = Database.sql("moderate");
        delete = Database.sql("delete");
    }

    /**
     * Выбирает вариант SQL с условием PUBLISHED и передаёт его в общий метод чтения.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    @Override
    public List<Recipe> findPublished() throws SQLException {
        return find(published, null);
    }

    /**
     * Выполняет выборку без фильтра по статусу для таблицы администратора.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    @Override
    public List<Recipe> findAll() throws SQLException {
        return find(all, null);
    }

    /**
     * Передаёт id автора в параметр WHERE, чтобы получить только его рецепты.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    @Override
    public List<Recipe> findByAuthor(int authorId) throws SQLException {
        return find(mine, authorId);
    }

    /**
     * Выполняет выборку с условием по id и возвращает единственную карточку либо null.
     * Видео, карточка ресурса по id (2:27:04–2:27:39): https://www.youtube.com/watch?v=IStRiOTzFjc&t=8824s
     */
    @Override
    public Recipe findById(int id) throws SQLException {
        List<Recipe> recipes = find(byId, id);
        return recipes.isEmpty() ? null : recipes.get(0);
    }

    // JOIN даёт по строке на продукт. Собираем строки одного id в одну карточку.
    /**
     * Открывает соединение, при необходимости связывает числовой параметр и перебирает ResultSet.
     * Запоминает карточки в LinkedHashMap, чтобы объединить строки одного рецепта и сохранить порядок SQL. NULL со стороны LEFT JOIN означает отсутствие продукта.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    private List<Recipe> find(String sql, Integer parameter) throws SQLException {
        Map<Integer, Recipe> recipes = new LinkedHashMap<>();
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setInt(1, parameter);
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int id = rows.getInt("id");
                    Recipe recipe = recipes.get(id);
                    if (recipe == null) {
                        recipe = new Recipe(id, rows.getString("title"), rows.getString("instructions"),
                                rows.getInt("category_id"), rows.getString("category"), rows.getString("author"),
                                rows.getString("moderator"), rows.getString("status"));
                        recipes.put(id, recipe);
                    }
                    int productId = rows.getInt("product_id");
                    if (!rows.wasNull()) {
                        recipe.getProducts().add(new Product(productId, rows.getString("product")));
                    }
                }
            }
        }
        return new ArrayList<>(recipes.values());
    }

    // Сохраняем карточку и все продукты одной транзакцией. Ошибка любого INSERT откатывает всё.
    /**
     * Открывает транзакцию, вставляет рецепт, читает сгенерированный id и сохраняет строки связи с продуктами.
     * В PUBLISHED автор-администратор записывается также модератором. Для PENDING модератор пока не назначен. После ошибки изменения откатываются.
     * ДЗ №4, составная транзакция: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L78-L86
     */
    @Override
    public int create(String title, String instructions, int categoryId, int authorId, String status,
                      List<Integer> products) throws SQLException {
        try (Connection connection = database.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(create, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, title);
                statement.setString(2, instructions);
                statement.setInt(3, categoryId);
                statement.setInt(4, authorId);
                statement.setString(5, status);
                if ("PUBLISHED".equals(status)) {
                    statement.setInt(6, authorId);
                } else {
                    statement.setNull(6, Types.INTEGER);
                }
                statement.executeUpdate();

                int id;
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("База не вернула id нового рецепта");
                    }
                    id = keys.getInt(1);
                }
                saveProducts(connection, id, products);
                connection.commit();
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // При редактировании сначала обновляем рецепт, затем заменяем список его продуктов.
    /**
     * За одну транзакцию обновляет карточку, удаляет старые строки связи и добавляет текущий список.
     * Если id не найден, возвращает false. При ошибке откат сохраняет предыдущую карточку и её список продуктов.
     * ДЗ №4, составная транзакция: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L78-L86
     */
    @Override
    public boolean update(int id, String title, String instructions, int categoryId, List<Integer> products)
            throws SQLException {
        try (Connection connection = database.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(update)) {
                statement.setString(1, title);
                statement.setString(2, instructions);
                statement.setInt(3, categoryId);
                statement.setInt(4, id);
                if (statement.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement remove = connection.prepareStatement(clearProducts)) {
                    remove.setInt(1, id);
                    remove.executeUpdate();
                }
                saveProducts(connection, id, products);
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Вставляет по одной паре recipe_id и product_id на уже открытом соединении.
     * Вызывающий create или update завершает либо откатывает всю операцию вместе с этими вставками.
     * ДЗ №4, составная транзакция: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L78-L86
     */
    private void saveProducts(Connection connection, int recipeId, List<Integer> products) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(addProduct)) {
            for (int productId : products) {
                statement.setInt(1, recipeId);
                statement.setInt(2, productId);
                statement.executeUpdate();
            }
        }
    }

    /**
     * Выполняет UPDATE статуса и модератора только для PENDING. Возвращает true, если изменилась одна строка.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    @Override
    public boolean moderate(int id, int moderatorId, String status) throws SQLException {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(moderate)) {
            statement.setString(1, status);
            statement.setInt(2, moderatorId);
            statement.setInt(3, id);
            // В SQL проверяется PENDING. Два администратора не перезапишут решение друг друга.
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Удаляет строку рецепта по параметру id. Внешний ключ с ON DELETE CASCADE очищает связи с продуктами.
     * ДЗ №4, ограничения и связи: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L40-L46
     */
    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(delete)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
