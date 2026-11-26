<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- Вариант закрытой страницы по роли из ДЗ №3.
     https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L94-L106
     Отображение кнопок служит для интерфейса, а полномочия проверяет фильтр на сервере. --%>
<site:layout title="${adminPage ? 'Админка' : 'Мои рецепты'}">
    <h1>${adminPage ? 'Админка рецептов' : 'Мои рецепты'}</h1>
    <p><a href="${pageContext.request.contextPath}/recipe/new">Добавить рецепт</a></p>
    <%-- Сервлет уже снял сообщение из сессии. В текущем JSP оно живёт только как атрибут запроса. --%>
    <c:if test="${not empty flash}">
        <p role="status"><c:out value="${flash}"/></p>
    </c:if>
    <c:if test="${empty recipes}">
        <p>Рецептов пока нет.</p>
    </c:if>
    <c:forEach var="recipe" items="${recipes}">
        <article class="managed-recipe">
            <h2><c:out value="${recipe.title}"/></h2>
            <p>Статус: <strong><c:out value="${recipe.statusLabel}"/></strong></p>
            <c:if test="${recipe.published}">
                <p><a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}">Открыть в каталоге</a></p>
            </c:if>
            <c:if test="${adminPage}">
                <p class="muted">Автор: <c:out value="${recipe.author}"/>.
                    <c:if test="${not empty recipe.moderator}">
                        Решение принял: <c:out value="${recipe.moderator}"/>.
                    </c:if>
                </p>
                <%-- Текст и состав ожидающего рецепта доступны здесь до публичной публикации. --%>
                <details>
                    <summary>Текст рецепта и продукты</summary>
                    <ul>
                        <c:forEach var="product" items="${recipe.products}">
                            <li><c:out value="${product.name}"/></li>
                        </c:forEach>
                    </ul>
                    <p class="instructions"><c:out value="${recipe.instructions}"/></p>
                </details>
                <p><a href="${pageContext.request.contextPath}/admin/recipe?id=${recipe.id}">Редактировать</a></p>
                <%-- Одно поле id и разные значения action дают три команды на одном URL.
                     Одобрение и отклонение показываются только для PENDING. --%>
                <form method="post" action="${pageContext.request.contextPath}/admin/recipes">
                    <input type="hidden" name="id" value="${recipe.id}">
                    <c:if test="${recipe.pending}">
                        <button type="submit" name="action" value="approve">Одобрить</button>
                        <button type="submit" name="action" value="reject">Отклонить</button>
                    </c:if>
                    <button type="submit" name="action" value="delete">Удалить</button>
                </form>
            </c:if>
        </article>
    </c:forEach>
</site:layout>
