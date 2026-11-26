-- Параметры (?) заполняются через PreparedStatement. Пример из ДЗ №4:
-- https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
-- Уникальность email гарантирует БД. При повторе INSERT не меняет таблицу.
-- Хеширование в SQL как в учебной демонстрации: https://www.youtube.com/watch?v=IStRiOTzFjc&t=10628s (2:57:08).
INSERT INTO users (email, password_hash) VALUES (?, md5(?))
