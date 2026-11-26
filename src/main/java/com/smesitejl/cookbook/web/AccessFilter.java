package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

// Общая проверка защищённых путей через WebFilter, как в видео.
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=11921s (3:18:41).
@WebFilter(urlPatterns = {"/admin/*", "/recipe/new", "/my-recipes", "/login", "/register", "/logout"})
public class AccessFilter implements Filter {
    /**
     * Читает существующую сессию и рассматривает сегмент маршрута без имени приложения.
     * Гостя с защищённой страницы отправляет на вход, вошедшего с /login или /register — в каталог. Пользователю без ADMIN закрывает /admin/* ответом 403. Остальные запросы идут в цепочку.
     * Видео, фильтр URL и проверка сессии (3:18:41–3:22:50): https://www.youtube.com/watch?v=IStRiOTzFjc&t=11921s
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        String path = req.getServletPath();

        // Вошедшему пользователю повторный вход и регистрация не нужны.
        if ("/register".equals(path) || "/login".equals(path)) {
            if (user != null) {
                resp.sendRedirect(req.getContextPath() + "/recipes");
                return;
            }
        } else if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        } else if (path.startsWith("/admin/") && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}
