package com.smesitejl.cookbook.model;

// Строка справочника, прочитанная из ResultSet. Геттеры позволяют JSP выводить свойства через EL.
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s (2:26:16).
public class Category {
    private final int id;
    private final String name;

    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
}
