-- Общая часть выборки рецептов. JOIN связывает строки по внешним ключам.
-- Связи и выборки из ДЗ №4: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L40-L76
SELECT r.id, r.title, r.instructions, r.status, r.category_id, c.name AS category,
       u.email AS author, m.email AS moderator, p.id AS product_id, p.name AS product
FROM recipes r
JOIN categories c ON c.id = r.category_id
JOIN users u ON u.id = r.author_id
LEFT JOIN users m ON m.id = r.moderator_id
LEFT JOIN recipe_products rp ON rp.recipe_id = r.id
LEFT JOIN products p ON p.id = rp.product_id
