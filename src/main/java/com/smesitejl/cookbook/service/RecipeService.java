package com.smesitejl.cookbook.service;

import com.smesitejl.cookbook.model.Category;
import com.smesitejl.cookbook.model.Product;
import com.smesitejl.cookbook.model.Recipe;
import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.repository.CategoryRepository;
import com.smesitejl.cookbook.repository.ProductRepository;
import com.smesitejl.cookbook.repository.RecipeRepository;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Источник разделения обязанностей: ДЗ №2, раздел «Архитектура и хранение данных».
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework2/README.md
// Здесь правила подбора и публикации. Сервлет получает форму, репозиторий работает с PostgreSQL.
public class RecipeService {
    private final RecipeRepository recipes;
    private final ProductRepository products;
    private final CategoryRepository categories;

    public RecipeService(RecipeRepository recipes, ProductRepository products, CategoryRepository categories) {
        this.recipes = recipes;
        this.products = products;
        this.categories = categories;
    }

    public List<Recipe> published() throws SQLException {
        return recipes.findPublished();
    }

    public List<Recipe> all() throws SQLException {
        return recipes.findAll();
    }

    public List<Recipe> byAuthor(User user) throws SQLException {
        return recipes.findByAuthor(user.getId());
    }

    public Recipe find(int id) throws SQLException {
        return recipes.findById(id);
    }

    public List<Product> products() throws SQLException {
        return products.findAll();
    }

    public List<Category> categories() throws SQLException {
        return categories.findAll();
    }

    // Перебираем продукты каждого опубликованного рецепта. Одного отсутствующего
    // продукта достаточно, чтобы блюдо не попало в выдачу.
    public List<Recipe> fromFridge(String[] rawProducts) throws SQLException {
        List<Integer> available = chosenProducts(rawProducts);
        if (available.isEmpty()) {
            throw new IllegalArgumentException("Отметьте продукты, которые есть у вас дома.");
        }
        List<Recipe> matches = new ArrayList<>();
        for (Recipe recipe : recipes.findPublished()) {
            boolean canCook = !recipe.getProducts().isEmpty();
            for (Product product : recipe.getProducts()) {
                if (!available.contains(product.getId())) {
                    canCook = false;
                    break;
                }
            }
            if (canCook) {
                matches.add(recipe);
            }
        }
        return matches;
    }

    // Форма никогда не определяет роль или статус. Их выбирает сервер по текущей сессии.
    // Проверка роли по сессии: https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s (3:24:48).
    public int create(User author, String title, String instructions, int category, List<Integer> productIds)
            throws SQLException {
        validate(title, instructions, category, productIds);
        String status = author.isAdmin() ? "PUBLISHED" : "PENDING";
        return recipes.create(title.strip(), instructions.strip(), category, author.getId(), status, productIds);
    }

    public boolean update(int id, String title, String instructions, int category, List<Integer> productIds)
            throws SQLException {
        validate(title, instructions, category, productIds);
        return recipes.update(id, title.strip(), instructions.strip(), category, productIds);
    }

    public boolean moderate(int id, User moderator, boolean approve) throws SQLException {
        return recipes.moderate(id, moderator.getId(), approve ? "PUBLISHED" : "REJECTED");
    }

    public boolean delete(int id) throws SQLException {
        return recipes.delete(id);
    }

    // Значения проверяем на сервере: клиент может прислать id, которых в форме не было.
    public List<Integer> chosenProducts(String[] submitted) throws SQLException {
        List<Integer> chosen = new ArrayList<>();
        if (submitted == null) {
            return chosen;
        }
        List<Product> known = products.findAll();
        if (submitted.length > known.size()) {
            throw new IllegalArgumentException("Проверьте список выбранных продуктов.");
        }
        for (String value : submitted) {
            int id = parseId(value, "Неверный продукт.");
            boolean found = false;
            for (Product product : known) {
                if (product.getId() == id) {
                    found = true;
                    break;
                }
            }
            if (!found || chosen.contains(id)) {
                throw new IllegalArgumentException("Проверьте список выбранных продуктов.");
            }
            chosen.add(id);
        }
        return chosen;
    }

    private void validate(String title, String instructions, int categoryId, List<Integer> productIds)
            throws SQLException {
        if (title == null || title.isBlank() || title.length() > 120) {
            throw new IllegalArgumentException("Введите название длиной до 120 символов.");
        }
        if (instructions == null || instructions.isBlank() || instructions.length() > 4000) {
            throw new IllegalArgumentException("Введите способ приготовления длиной до 4000 символов.");
        }
        if (productIds.isEmpty()) {
            throw new IllegalArgumentException("Выберите хотя бы один продукт.");
        }
        for (Category category : categories.findAll()) {
            if (category.getId() == categoryId) {
                return;
            }
        }
        throw new IllegalArgumentException("Выберите категорию из списка.");
    }

    public static int parseId(String value, String message) {
        try {
            int id = Integer.parseInt(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Пустая строка, текст и слишком большое число обрабатываются одинаково.
        }
        throw new IllegalArgumentException(message);
    }
}
