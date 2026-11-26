<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- Обычная HTML-форма с POST, как в ДЗ №3. Сервер проверяет поля повторно.
     https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L74-L80
     При ошибке сервлет передаёт назад введённые значения, чтобы не заполнять форму с нуля. --%>
<site:layout title="${editing ? 'Редактировать рецепт' : 'Добавить рецепт'}">
    <h1>${editing ? 'Редактировать рецепт' : 'Добавить рецепт'}</h1>
    <%-- Режим формы приходит из сервлета. Роль из сессии используется только для подписи и подсказки. --%>
    <c:if test="${!editing && !sessionScope.user.admin}">
        <p>Рецепт появится в каталоге после проверки администратором.</p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="error" role="alert"><c:out value="${error}"/></p>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}${editing ? '/admin/recipe' : '/recipe/new'}">
        <%-- При редактировании id идёт в POST. Наличие ADMIN по-прежнему проверяет фильтр. --%>
        <c:if test="${editing}">
            <input type="hidden" name="id" value="${id}">
        </c:if>
        <p>
            <label for="title">Название</label>
            <input id="title" name="title" maxlength="120" required value="<c:out value='${title}'/>">
        </p>
        <p>
            <label for="category">Категория</label>
            <select id="category" name="category" required>
                <option value="">Выберите категорию</option>
                <c:forEach var="item" items="${categories}">
                    <option value="${item.id}" <c:if test="${item.id == category}">selected</c:if>><c:out value="${item.name}"/></option>
                </c:forEach>
            </select>
        </p>
        <%-- Одинаковое имя product собирает id отмеченных продуктов. Сервис сверяет их со справочником. --%>
        <fieldset>
            <legend>Необходимые продукты</legend>
            <div class="products">
                <c:forEach var="product" items="${products}">
                    <label>
                        <input type="checkbox" name="product" value="${product.id}"
                               <c:if test="${selectedProducts[product.id]}">checked</c:if>>
                        <c:out value="${product.name}"/>
                    </label>
                </c:forEach>
            </div>
        </fieldset>
        <p>
            <label for="instructions">Приготовление (укажите количество продуктов)</label>
            <textarea id="instructions" name="instructions" rows="7" maxlength="4000" required><c:out value="${instructions}"/></textarea>
        </p>
        <%-- Кнопка описывает ожидаемый результат. Фактический статус выставляет RecipeService на сервере. --%>
        <button type="submit">${editing ? 'Сохранить изменения' : (sessionScope.user.admin ? 'Опубликовать' : 'Отправить на модерацию')}</button>
    </form>
</site:layout>
