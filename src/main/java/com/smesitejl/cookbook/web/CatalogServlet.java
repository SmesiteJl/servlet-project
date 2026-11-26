package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.model.Recipe;
import com.smesitejl.cookbook.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Сервлет раскладывает данные по атрибутам и передаёт в JSP, как UserController в репозитории.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/src/main/java/ru/itis/java_505_2627/UserController.java#L17-L27
public class CatalogServlet extends HttpServlet {
    /**
     * Разделяет три сценария: каталог, карточка по id и подбор по холодильнику.
     * Для каталога кладёт в запрос продукты и опубликованные рецепты. Для карточки проверяет статус и передаёт единственный рецепт в JSP.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RecipeService recipes = (RecipeService) getServletContext().getAttribute("recipes");
        String path = req.getServletPath();

        try {
            if ("/recipe".equals(path)) {
                int id = RecipeService.parseId(req.getParameter("id"), "Неверный номер рецепта.");
                Recipe recipe = recipes.find(id);
                // Публичная карточка не раскрывает рецепт до решения модератора.
                if (recipe == null || !recipe.isPublished()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("recipe", recipe);
                req.getRequestDispatcher("/WEB-INF/jsp/recipe.jsp").forward(req, resp);
                return;
            }
            if ("/fridge".equals(path)) {
                showMatches(req, resp, recipes);
                return;
            }
            req.setAttribute("products", recipes.products());
            req.setAttribute("recipes", recipes.published());
            req.getRequestDispatcher("/WEB-INF/jsp/catalog.jsp").forward(req, resp);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Не удалось прочитать каталог", e);
        }
    }

    // ДЗ №3 показывает два формата ответа. Для fetch отправляем JSON, для обычной формы — JSP.
    // https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L82-L84
    /**
     * Проверяет заголовок X-Requested-With и вызывает сервис подбора.
     * Для AJAX возвращает JSON-массив числовых id. Для обычного GET передаёт JSP отмеченные продукты, карту совпадений и сообщение результата.
     * ДЗ №3, AJAX и JSON: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L82-L84
     */
    private void showMatches(HttpServletRequest req, HttpServletResponse resp, RecipeService recipes)
            throws SQLException, IOException, ServletException {
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
        List<Recipe> matches;
        try {
            matches = recipes.fromFridge(req.getParameterValues("product"));
        } catch (IllegalArgumentException e) {
            if (ajax) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("fridgeMessage", e.getMessage());
            req.setAttribute("products", recipes.products());
            req.setAttribute("recipes", recipes.published());
            req.getRequestDispatcher("/WEB-INF/jsp/catalog.jsp").forward(req, resp);
            return;
        }

        if (ajax) {
            // Заголовки и названия уже безопасно выведены в JSP. В JSON достаточно числовых id.
            resp.setContentType("application/json;charset=UTF-8");
            PrintWriter writer = resp.getWriter();
            writer.write("[");
            for (int index = 0; index < matches.size(); index++) {
                if (index > 0) {
                    writer.write(",");
                }
                writer.write(Integer.toString(matches.get(index).getId()));
            }
            writer.write("]");
            return;
        }

        Map<Integer, Boolean> selected = new HashMap<>();
        for (int id : recipes.chosenProducts(req.getParameterValues("product"))) {
            selected.put(id, true);
        }
        Map<Integer, Boolean> matching = new HashMap<>();
        for (Recipe recipe : matches) {
            matching.put(recipe.getId(), true);
        }
        // Сохраняем в HTML весь каталог, чтобы следующий выбор через AJAX мог снова открыть скрытые строки.
        req.setAttribute("products", recipes.products());
        req.setAttribute("selectedProducts", selected);
        req.setAttribute("matchingRecipes", matching);
        req.setAttribute("recipes", recipes.published());
        req.setAttribute("fridgeMessage", matches.isEmpty()
                ? "Из этих продуктов пока ничего не подобрать."
                : "Подходящих рецептов: " + matches.size());
        req.setAttribute("filtered", true);
        req.getRequestDispatcher("/WEB-INF/jsp/catalog.jsp").forward(req, resp);
    }
}
