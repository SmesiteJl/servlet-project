package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

// Страница администратора и проверка прав через сессию описаны в ДЗ №3.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L94-L106
// AccessFilter проверяет права до входа в оба обработчика.
public class RecipeManagementServlet extends HttpServlet {
    /**
     * Для административного URL загружает все рецепты, для /my-recipes — записи текущего автора.
     * Переносит одноразовое сообщение из сессии в запрос, удаляет его из сессии и открывает manage.jsp.
     * ДЗ №3, вход, роли и сессия: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L94-L106
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RecipeService recipes = (RecipeService) getServletContext().getAttribute("recipes");
        HttpSession session = req.getSession();
        boolean adminPage = "/admin/recipes".equals(req.getServletPath());
        User user = (User) session.getAttribute("user");
        try {
            req.setAttribute("recipes", adminPage ? recipes.all() : recipes.byAuthor(user));
            req.setAttribute("adminPage", adminPage);
            // Сообщение хранится до первого GET после редиректа, затем его можно удалить.
            req.setAttribute("flash", session.getAttribute("flash"));
            session.removeAttribute("flash");
            req.getRequestDispatcher("/WEB-INF/jsp/manage.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Не удалось прочитать список рецептов", e);
        }
    }

    /**
     * На административном URL читает id и действие кнопки, передаёт в сервис одобрение, отклонение или удаление.
     * При успехе сохраняет сообщение в сессию и перенаправляет на GET. 409 означает, что ожидающий рецепт уже обработан другим запросом или удалён.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/admin/recipes".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        RecipeService recipes = (RecipeService) getServletContext().getAttribute("recipes");
        User moderator = (User) req.getSession().getAttribute("user");
        try {
            int id = RecipeService.parseId(req.getParameter("id"), "Неверный номер рецепта.");
            String action = req.getParameter("action");
            String message;
            if ("approve".equals(action) || "reject".equals(action)) {
                boolean approve = "approve".equals(action);
                if (!recipes.moderate(id, moderator, approve)) {
                    resp.sendError(HttpServletResponse.SC_CONFLICT, "Рецепт уже обработан или удалён.");
                    return;
                }
                message = approve ? "Рецепт опубликован." : "Рецепт отклонён.";
            } else if ("delete".equals(action)) {
                if (!recipes.delete(id)) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                message = "Рецепт удалён.";
            } else {
                throw new IllegalArgumentException("Неизвестное действие.");
            }
            req.getSession().setAttribute("flash", message);
            resp.sendRedirect(req.getContextPath() + "/admin/recipes");
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Не удалось изменить рецепт", e);
        }
    }
}
