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

    /**
     * Получает интерфейсы каталога, продуктов и категорий. Список продуктов используется и в форме, и в подборе.
     * ДЗ №2, отдельные классы сервисов: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework2/README.md
     */
    public RecipeService(RecipeRepository recipes, ProductRepository products, CategoryRepository categories) {
        this.recipes = recipes;
        this.products = products;
        this.categories = categories;
    }

    /**
     * Возвращает только опубликованные рецепты. Этот список разрешено открыть посетителю без сессии.
     * Видео, DAO и модели результата (2:26:16): https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s
     */
    public List<Recipe> published() throws SQLException {
        return recipes.findPublished();
    }

    /**
     * Загружает рецепты во всех статусах для админки. Право открыть админку проверяет AccessFilter.
     * Видео, роль пользователя и условная навигация (3:24:48–3:27:44): https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s
     */
    public List<Recipe> all() throws SQLException {
        return recipes.findAll();
    }

    /**
     * Берёт id пользователя из объекта сессии и загружает его собственные рецепты во всех статусах.
     * Видео, запись пользователя в сессию (3:11:07): https://www.youtube.com/watch?v=IStRiOTzFjc&t=11467s
     */
    public List<Recipe> byAuthor(User user) throws SQLException {
        return recipes.findByAuthor(user.getId());
    }

    /**
     * Получает рецепт по числовому id; возвращает null, если записи нет. На публичном маршруте сервлет отдельно проверяет статус.
     * Видео, карточка ресурса по id (2:27:04–2:27:39): https://www.youtube.com/watch?v=IStRiOTzFjc&t=8824s
     */
    public Recipe find(int id) throws SQLException {
        return recipes.findById(id);
    }

    /**
     * Читает справочник продуктов для чекбоксов холодильника и формы рецепта.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public List<Product> products() throws SQLException {
        return products.findAll();
    }

    /**
     * Читает справочник категорий для выпадающего списка формы.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public List<Category> categories() throws SQLException {
        return categories.findAll();
    }

    // Перебираем продукты каждого опубликованного рецепта. Одного отсутствующего
    // продукта достаточно, чтобы блюдо не попало в выдачу.
    /**
     * Принимает выбранные в форме id, проверяет их и перебирает опубликованные рецепты.
     * Правило этой работы: рецепт подходит, когда каждый обязательный продукт есть среди выбранных. Лишние продукты не мешают.
     * ДЗ №3, AJAX и JSON: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L82-L84
     */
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
    /**
     * Проверяет поля и сохраняет рецепт от имени пользователя из сессии.
     * Правило этой работы: администратор создаёт PUBLISHED, обычный пользователь — PENDING. Статус из HTTP-параметров не читается.
     * Видео, роль пользователя и условная навигация (3:24:48–3:27:44): https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s
     */
    public int create(User author, String title, String instructions, int category, List<Integer> productIds)
            throws SQLException {
        validate(title, instructions, category, productIds);
        String status = author.isAdmin() ? "PUBLISHED" : "PENDING";
        return recipes.create(title.strip(), instructions.strip(), category, author.getId(), status, productIds);
    }

    /**
     * Проверяет новые данные и передаёт их в репозиторий. Возвращает false, если рецепт уже отсутствует. Статус остаётся прежним.
     * ДЗ №4, составная транзакция: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L78-L86
     */
    public boolean update(int id, String title, String instructions, int category, List<Integer> productIds)
            throws SQLException {
        validate(title, instructions, category, productIds);
        return recipes.update(id, title.strip(), instructions.strip(), category, productIds);
    }

    /**
     * Преобразует действие администратора в PUBLISHED или REJECTED, передаёт id рецепта и модератора.
     * Репозиторий вернёт false, если рецепт уже обработан или удалён.
     * Видео, роль пользователя и условная навигация (3:24:48–3:27:44): https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s
     */
    public boolean moderate(int id, User moderator, boolean approve) throws SQLException {
        return recipes.moderate(id, moderator.getId(), approve ? "PUBLISHED" : "REJECTED");
    }

    /**
     * Удаляет рецепт по id. false означает, что записи с таким id больше нет.
     * ДЗ №4, JDBC и маппинг: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
     */
    public boolean delete(int id) throws SQLException {
        return recipes.delete(id);
    }

    // Значения проверяем на сервере: клиент может прислать id, которых в форме не было.
    /**
     * Разбирает массив значений одноимённых чекбоксов. Пустой параметр даёт пустой список.
     * Каждый id должен быть положительным, присутствовать в справочнике и встречаться один раз.
     * ДЗ №1, базовые HTML-формы: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework1/README.md#L13-L20
     */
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

    /**
     * Проверяет название и инструкцию, требует хотя бы один продукт и существующую категорию.
     * При ошибке выбрасывает IllegalArgumentException, текст которой сервлет показывает рядом с формой.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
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

    /**
     * Разбирает строковый HTTP-параметр в положительный int. При ошибке передаёт понятное сообщение вызывающему сервлету.
     * Учебный UserServlet, параметры и код 400: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/src/main/java/ru/itis/java_505_2627/UserServlet.java#L14-L30
     */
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
