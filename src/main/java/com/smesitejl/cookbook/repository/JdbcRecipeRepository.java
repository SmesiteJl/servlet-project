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

    @Override
    public List<Recipe> findPublished() throws SQLException {
        return find(published, null);
    }

    @Override
    public List<Recipe> findAll() throws SQLException {
        return find(all, null);
    }

    @Override
    public List<Recipe> findByAuthor(int authorId) throws SQLException {
        return find(mine, authorId);
    }

    @Override
    public Recipe findById(int id) throws SQLException {
        List<Recipe> recipes = find(byId, id);
        return recipes.isEmpty() ? null : recipes.get(0);
    }

    // JOIN даёт по строке на продукт. Собираем строки одного id в одну карточку.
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

    private void saveProducts(Connection connection, int recipeId, List<Integer> products) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(addProduct)) {
            for (int productId : products) {
                statement.setInt(1, recipeId);
                statement.setInt(2, productId);
                statement.executeUpdate();
            }
        }
    }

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

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(delete)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
