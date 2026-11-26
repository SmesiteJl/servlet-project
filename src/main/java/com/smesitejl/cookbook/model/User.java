package com.smesitejl.cookbook.model;

// Объект пользователя для сессии из демонстрации (3:11:07).
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=11467s
// В объект кладём только идентификатор, email и роль.
public class User {
    private final int id;
    private final String email;
    private final String role;

    public User(int id, String email, String role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
