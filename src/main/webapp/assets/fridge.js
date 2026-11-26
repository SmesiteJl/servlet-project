// fetch, JSON и обновление DOM без перезагрузки показаны в ДЗ №3 (раздел «Корзина»).
// https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L82-L84
const fridgeForm = document.getElementById("fridge-form");
const fridgeStatus = document.getElementById("fridge-status");
const catalogHeading = document.getElementById("catalog-heading");
const recipeRows = document.querySelectorAll("#recipe-list [data-recipe-id]");

// Обработчик перехватывает обычный GET при включённом JavaScript. При выключенном
// JavaScript браузер отправляет ту же форму самостоятельно, а сервер отдаёт JSP.
fridgeForm.addEventListener("submit", async function (event) {
    event.preventDefault();
    const products = fridgeForm.querySelectorAll('input[name="product"]:checked');
    if (products.length === 0) {
        fridgeStatus.textContent = "Отметьте продукты, которые есть у вас дома.";
        return;
    }

    const parameters = [];
    for (const product of products) {
        // Сервер принимает обычные параметры формы. Значения чекбоксов — числовые id.
        parameters.push("product=" + product.value);
    }

    const submit = fridgeForm.querySelector("button");
    // Пока запрос в полёте, кнопка не может запустить такой же запрос повторно.
    submit.disabled = true;
    fridgeStatus.textContent = "Подбираем рецепты…";
    try {
        // По заголовку сервлет выбирает JSON вместо страницы. URL формы уже учитывает контекст WAR.
        const response = await fetch(fridgeForm.action + "?" + parameters.join("&"), {
            headers: { "X-Requested-With": "XMLHttpRequest" }
        });
        if (!response.ok) {
            fridgeStatus.textContent = "Не удалось подобрать рецепты. Проверьте выбранные продукты.";
            return;
        }

        const matches = await response.json();
        catalogHeading.textContent = "Можно приготовить";
        // Названия и ссылки уже выведены с экранированием в JSP. Меняем видимость строк по id.
        for (const row of recipeRows) {
            row.hidden = !matches.includes(Number(row.dataset.recipeId));
        }
        fridgeStatus.textContent = matches.length === 0 ? "Из этих продуктов пока ничего не подобрать."
            : "Подходящих рецептов: " + matches.length;
    } catch (error) {
        fridgeStatus.textContent = "Сервер недоступен. Попробуйте ещё раз.";
    } finally {
        // Повторная отправка становится доступна и после успеха, и после ошибки.
        submit.disabled = false;
    }
});
