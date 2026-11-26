-- Параметры (?) заполняются через PreparedStatement. Пример из ДЗ №4:
-- https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework4/README.md#L66-L76
-- Записывает решение и id администратора для PENDING. Условие не даёт перезаписать уже принятое решение.
UPDATE recipes SET status = ?, moderator_id = ? WHERE id = ? AND status = 'PENDING'
