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

    /**
     * Создаёт карточку по первой строке результата JDBC. Репозиторий потом добавит в неё продукты из строк того же id.
     * Видео, DAO и модели результата (2:26:16): https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s
     */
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

    /**
     * Возвращает id рецепта для ссылок, форм модерации и результата AJAX.
     */
    public int getId() { return id; }
    /**
     * Возвращает заголовок карточки и название в списках.
     */
    public String getTitle() { return title; }
    /**
     * Возвращает сохранённый текст приготовления для карточки и редактирования.
     */
    public String getInstructions() { return instructions; }
    /**
     * Возвращает ключ текущей категории, чтобы выделить её в форме редактирования.
     */
    public int getCategoryId() { return categoryId; }
    /**
     * Возвращает имя категории, прочитанное через JOIN, для показа в каталоге.
     */
    public String getCategory() { return category; }
    /**
     * Возвращает email автора для служебного просмотра в админке.
     */
    public String getAuthor() { return author; }
    /**
     * Возвращает email администратора, принявшего решение, или null, пока такого решения нет.
     */
    public String getModerator() { return moderator; }
    /**
     * Даёт список продуктов. DAO наполняет его после чтения строк, сервис и JSP используют его для подбора и показа.
     */
    public List<Product> getProducts() { return products; }
    /**
     * Проверяет PUBLISHED. Публичный сервлет использует этот признак перед показом карточки.
     */
    public boolean isPublished() { return "PUBLISHED".equals(status); }
    /**
     * Проверяет PENDING. JSP использует признак, чтобы показать кнопки одобрения и отклонения.
     */
    public boolean isPending() { return "PENDING".equals(status); }

    /**
     * Преобразует код из БД в подпись «Опубликован», «На модерации» или «Отклонён» для JSP.
     * Учебный users.jsp, доступ к данным из EL и JSTL: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/src/main/webapp/users.jsp#L16-L28
     */
    public String getStatusLabel() {
        if (isPublished()) {
            return "Опубликован";
        }
        return isPending() ? "На модерации" : "Отклонён";
    }
}
