package com.smesitejl.cookbook.model;

// Строка справочника, прочитанная из ResultSet. Геттеры позволяют JSP выводить свойства через EL.
// https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s (2:26:16).
public class Product {
    private final int id;
    private final String name;

    /**
     * Создаёт запись справочника из id и имени продукта, прочитанных из БД.
     * Видео, DAO и модели результата (2:26:16): https://www.youtube.com/watch?v=IStRiOTzFjc&t=8776s
     */
    public Product(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Возвращает ключ продукта для чекбокса, связи с рецептом и сравнения при подборе.
     */
    public int getId() { return id; }
    /**
     * Возвращает название, которое JSP показывает рядом с чекбоксом и в карточке.
     * Учебный users.jsp, доступ к данным из EL и JSTL: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/src/main/webapp/users.jsp#L16-L28
     */
    public String getName() { return name; }
}
