package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.model.User;
import com.smesitejl.cookbook.service.AccountService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

// HTML-форма работает через POST. При успехе redirect, при ошибке forward на форму.
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L94-L115
public class AuthServlet extends HttpServlet {
    /**
     * Открывает форму входа или регистрации в зависимости от URL. Выход через GET запрещён ответом 405.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        showForm(req, resp);
    }

    /**
     * При /logout инвалидирует сессию. При /register проверяет форму, создаёт аккаунт и перенаправляет на вход.
     * При /login проверяет пароль и создаёт новую сессию с пользователем. Для ошибок формы возвращает 400 и HTTP forward, пароль в атрибуты JSP не записывает.
     * ДЗ №3, вход, роли и сессия: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L94-L106
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/recipes");
            return;
        }
        AccountService accounts = (AccountService) getServletContext().getAttribute("accounts");
        boolean registration = "/register".equals(req.getServletPath());
        String email = req.getParameter("email");
        if (email != null) {
            email = email.strip();
        }
        String password = req.getParameter("password");
        req.setAttribute("email", email);

        try {
            email = accounts.validate(email, password, registration);
            if (registration) {
                if (!accounts.register(email, password)) {
                    throw new IllegalArgumentException("Этот email уже зарегистрирован.");
                }
                resp.sendRedirect(req.getContextPath() + "/login?registered=1");
                return;
            }

            User user = accounts.login(email, password);
            if (user == null) {
                throw new IllegalArgumentException("Неверный email или пароль.");
            }

            // Запись User в HttpSession показана в 3:11:07.
            // https://www.youtube.com/watch?v=IStRiOTzFjc&t=11467s
            // Открываем новую сессию после проверки пароля.
            HttpSession previous = req.getSession(false);
            if (previous != null) {
                previous.invalidate();
            }
            req.getSession().setAttribute("user", user);
            resp.sendRedirect(req.getContextPath() + "/recipes");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", e.getMessage());
            showForm(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при работе с пользователем", e);
        }
    }

    /**
     * Передаёт auth.jsp признак регистрации, чтобы одна страница показала правильный заголовок, кнопку и адрес POST.
     * ДЗ №3, Servlet → JSP и redirect: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L29-L38
     */
    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("registration", "/register".equals(req.getServletPath()));
        req.getRequestDispatcher("/WEB-INF/jsp/auth.jsp").forward(req, resp);
    }
}
