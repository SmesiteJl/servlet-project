package com.smesitejl.cookbook.web;

import com.smesitejl.cookbook.repository.Database;
import com.smesitejl.cookbook.repository.JdbcCategoryRepository;
import com.smesitejl.cookbook.repository.JdbcProductRepository;
import com.smesitejl.cookbook.repository.JdbcRecipeRepository;
import com.smesitejl.cookbook.repository.JdbcUserRepository;
import com.smesitejl.cookbook.service.AccountService;
import com.smesitejl.cookbook.service.RecipeService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.IOException;

// Listener создаёт DAO и сервисы один раз при запуске контейнера.
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=5663s (1:34:23)
// Контекст хранит общие сервисы. Сессия хранит данные конкретного посетителя.
@WebListener
public class AppListener implements ServletContextListener {
    /**
     * При развёртывании создаёт объект подключения, JDBC-репозитории и сервисы, доступные сервлетам через контекст.
     * Исключение при чтении настроек или загрузке драйвера прерывает инициализацию, чтобы сайт не стартовал с неполной настройкой.
     * Видео, listener и общие сервисы в контексте (1:33:14–1:35:19): https://www.youtube.com/watch?v=IStRiOTzFjc&t=5594s
     */
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        try {
            Database database = new Database();
            context.setAttribute("accounts", new AccountService(new JdbcUserRepository(database)));
            context.setAttribute("recipes", new RecipeService(new JdbcRecipeRepository(database),
                    new JdbcProductRepository(database), new JdbcCategoryRepository(database)));
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Не удалось настроить сайт рецептов", e);
        }
    }
}
