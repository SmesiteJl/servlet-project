package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.model.Product;
import com.smesitejl.cookbook.model.Recipe;
import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Один шаблон формы обслуживает добавление и редактирование.
// Forward и redirect после POST взяты из ДЗ №3:
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
public class RecipeFormServlet extends HttpServlet {
    /**
     * Открывает пустую форму нового рецепта. На защищённом адресе редактирования загружает карточку и выбранные ранее продукты.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RecipeService recipes = (RecipeService) getServletContext().getAttribute("recipes");
        boolean editing = "/admin/recipe".equals(req.getServletPath());
        Map<Integer, Boolean> selected = new HashMap<>();
        try {
            if (editing) {
                int id = RecipeService.parseId(req.getParameter("id"), "Неверный номер рецепта.");
                Recipe recipe = recipes.find(id);
                if (recipe == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("id", id);
                req.setAttribute("title", recipe.getTitle());
                req.setAttribute("instructions", recipe.getInstructions());
                req.setAttribute("category", recipe.getCategoryId());
                for (Product product : recipe.getProducts()) {
                    selected.put(product.getId(), true);
                }
            }
            req.setAttribute("selectedProducts", selected);
            showForm(req, resp, recipes, editing);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Не удалось открыть форму рецепта", e);
        }
    }

    /**
     * Читает поля и передаёт их сервису. При ошибке возвращает форму с прежним вводом и сообщением.
     * После успеха перенаправляет на GET: админа после создания — на публичную карточку, автора — к своим рецептам, после редактирования — в админку.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RecipeService recipes = (RecipeService) getServletContext().getAttribute("recipes");
        User user = (User) req.getSession().getAttribute("user");
        boolean editing = "/admin/recipe".equals(req.getServletPath());
        int id = 0;
        if (editing) {
            try {
                id = RecipeService.parseId(req.getParameter("id"), "Неверный номер рецепта.");
            } catch (IllegalArgumentException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                return;
            }
        }

        String title = req.getParameter("title");
        String instructions = req.getParameter("instructions");
        req.setAttribute("id", id);
        req.setAttribute("title", title);
        req.setAttribute("instructions", instructions);

        try {
            try {
                int category = RecipeService.parseId(req.getParameter("category"), "Выберите категорию.");
                req.setAttribute("category", category);

                List<Integer> products = recipes.chosenProducts(req.getParameterValues("product"));
                Map<Integer, Boolean> selected = new HashMap<>();
                for (int productId : products) {
                    selected.put(productId, true);
                }
                req.setAttribute("selectedProducts", selected);

                if (editing) {
                    if (!recipes.update(id, title, instructions, category, products)) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    req.getSession().setAttribute("flash", "Изменения сохранены.");
                    resp.sendRedirect(req.getContextPath() + "/admin/recipes");
                } else {
                    int newId = recipes.create(user, title, instructions, category, products);
                    if (user.isAdmin()) {
                        resp.sendRedirect(req.getContextPath() + "/recipe?id=" + newId);
                    } else {
                        req.getSession().setAttribute("flash", "Рецепт отправлен на модерацию.");
                        resp.sendRedirect(req.getContextPath() + "/my-recipes");
                    }
                }
            } catch (IllegalArgumentException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                req.setAttribute("error", e.getMessage());
                showForm(req, resp, recipes, editing);
            }
        } catch (SQLException e) {
            throw new ServletException("Не удалось сохранить рецепт", e);
        }
    }

    /**
     * Подкладывает список продуктов, категорий и режим формы, затем выполняет forward на общий JSP-шаблон.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    private void showForm(HttpServletRequest req, HttpServletResponse resp, RecipeService recipes, boolean editing)
            throws SQLException, ServletException, IOException {
        req.setAttribute("editing", editing);
        req.setAttribute("categories", recipes.categories());
        req.setAttribute("products", recipes.products());
        req.getRequestDispatcher("/WEB-INF/jsp/recipe-form.jsp").forward(req, resp);
    }
}
