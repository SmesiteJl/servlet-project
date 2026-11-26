-- Параметры (?) заполняются через PreparedStatement. Пример из ДЗ №4:
-- https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
-- Проверяем пароль по хешу, наружу возвращаем только безопасные поля аккаунта.
-- https://www.youtube.com/watch?v=IStRiOTzFjc&t=11226s (3:07:06).
SELECT id, email, role FROM users WHERE email = ? AND password_hash = md5(?)
