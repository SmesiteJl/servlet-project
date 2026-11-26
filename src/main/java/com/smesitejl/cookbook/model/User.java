package com.smesitejl.cookbook.model;

// Объект пользователя для сессии из демонстрации (3:11:07).
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=11467s
// В объект кладём только идентификатор, email и роль.
public class User {
    private final int id;
    private final String email;
    private final String role;

    /**
     * Создаёт объект для хранения в сессии. Содержит id, email и роль; пароль и хеш остаются в слое БД.
     * Видео, запись пользователя в сессию (3:11:07): https://www.youtube.com/watch?v=IStRiOTzFjc&t=11467s
     */
    public User(int id, String email, String role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }

    /**
     * Возвращает ключ учётной записи. Его используем как автора рецепта и как ссылку на модератора.
     */
    public int getId() { return id; }
    /**
     * Возвращает email учётной записи.
     */
    public String getEmail() { return email; }
    /**
     * Проверяет признак ADMIN. JSP читает его как свойство admin, а фильтр использует для контроля доступа.
     * Видео, роль пользователя и условная навигация (3:24:48–3:27:44): https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s
     */
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
