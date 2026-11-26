package com.smesitejl.cookbook.model;

import java.util.ArrayList;
import java.util.List;

// Модель каталога с обычными геттерами для JSP, по примеру вывода книг из БД.
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s (2:26:16).
public class Recipe {
    private final int id;
    private final String title;
    private final String instructions;
    private final int categoryId;
    private final String category;
    private final String author;
    private final String moderator;
    private final String status;
    private final List<Product> products = new ArrayList<>();

    public Recipe(int id, String title, String instructions, int categoryId, String category, String author,
                  String moderator, String status) {
        this.id = id;
        this.title = title;
        this.instructions = instructions;
        this.categoryId = categoryId;
        this.category = category;
        this.author = author;
        this.moderator = moderator;
        this.status = status;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getInstructions() { return instructions; }
    public int getCategoryId() { return categoryId; }
    public String getCategory() { return category; }
    public String getAuthor() { return author; }
    public String getModerator() { return moderator; }
    public List<Product> getProducts() { return products; }
    public boolean isPublished() { return "PUBLISHED".equals(status); }
    public boolean isPending() { return "PENDING".equals(status); }

    public String getStatusLabel() {
        if (isPublished()) {
            return "Опубликован";
        }
        return isPending() ? "На модерации" : "Отклонён";
    }
}
