<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- Отдельная карточка по id, как карточка книги (2:27:04).
     https://www.youtube.com/watch?v=IStRiOTzFjc&t=8824s
     c:out выводит пользовательский текст как текст. --%>
<site:layout title="${recipe.title}">
    <article>
        <h1><c:out value="${recipe.title}"/></h1>
        <p class="muted"><c:out value="${recipe.category}"/></p>
        <%-- Контроллер передал готовый объект recipe. JSP только перебирает список, прочитанный из БД. --%>
        <h2>Необходимые продукты</h2>
        <ul>
            <c:forEach var="product" items="${recipe.products}">
                <li><c:out value="${product.name}"/></li>
            </c:forEach>
        </ul>
        <h2>Приготовление</h2>
        <%-- c:out экранирует HTML автора. CSS white-space сохраняет переносы строк текста. --%>
        <p class="instructions"><c:out value="${recipe.instructions}"/></p>
    </article>
</site:layout>
