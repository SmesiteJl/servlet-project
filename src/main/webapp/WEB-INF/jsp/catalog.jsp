<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- JSTL выводит данные сервлета, как в users.jsp:
     https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/src/main/webapp/users.jsp#L18-L28
     Одинаковое имя checkbox позволяет отправить список продуктов одной HTML-формой. --%>
<site:layout title="Рецепты">
    <h1>Книга рецептов</h1>
    <section aria-labelledby="fridge-heading">
        <h2 id="fridge-heading">Что есть в холодильнике?</h2>
        <form id="fridge-form" method="get" action="${pageContext.request.contextPath}/fridge">
            <%-- Список идёт из products. При обычном GET карта selectedProducts восстанавливает галочки. --%>
            <fieldset>
                <legend>Отметьте продукты, которые у вас есть</legend>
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
            <button type="submit">Подобрать рецепты</button>
            <a href="${pageContext.request.contextPath}/recipes">Показать все рецепты</a>
        </form>
        <%-- role="status" сообщает об изменении текста. JavaScript обновляет этот же элемент после fetch. --%>
        <p id="fridge-status" role="status"><c:out value="${fridgeMessage}"/></p>
    </section>
    <section aria-labelledby="catalog-heading">
        <h2 id="catalog-heading"><c:choose><c:when test="${filtered}">Можно приготовить</c:when><c:otherwise>Все рецепты</c:otherwise></c:choose></h2>
        <c:if test="${empty recipes && !filtered}">
            <p>Опубликованных рецептов пока нет.</p>
        </c:if>
        <%-- data-recipe-id связывает HTML-строку с числом из JSON. hidden скрывает несовпадения.
             AJAX и обновление страницы описаны в ДЗ №3: https://github.com/DeM0NChiCk/Java_505_26-27/blob/58da867f7cbd6920e8a040216b7965efb5d5813c/homework3/README.md#L82-L84 --%>
        <ul id="recipe-list">
            <c:forEach var="recipe" items="${recipes}">
                <li data-recipe-id="${recipe.id}" <c:if test="${filtered && !matchingRecipes[recipe.id]}">hidden</c:if>>
                    <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}"><c:out value="${recipe.title}"/></a>
                    <span class="muted">(<c:out value="${recipe.category}"/>)</span>
                </li>
            </c:forEach>
        </ul>
    </section>
    <script src="${pageContext.request.contextPath}/assets/fridge.js" defer></script>
</site:layout>
