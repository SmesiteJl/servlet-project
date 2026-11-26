<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Навигация вынесена в тег по примеру общего каркаса из видео (1:15:42).
     https://www.youtube.com/watch?v=IStRiOTzFjc&t=4542s
     Ссылки начинаются с contextPath, чтобы WAR можно было развернуть под своим именем
     (56:35) https://www.youtube.com/watch?v=IStRiOTzFjc&t=3395s. --%>
<header>
    <nav aria-label="Основная навигация">
        <a href="${pageContext.request.contextPath}/recipes">Рецепты</a>
        <%-- Выбор ссылок по пользователю в сессии и его роли из видео (3:24:48–3:27:44).
             https://www.youtube.com/watch?v=IStRiOTzFjc&t=12288s --%>
        <c:choose>
            <c:when test="${empty sessionScope.user}">
                <a href="${pageContext.request.contextPath}/login">Войти</a>
                <a href="${pageContext.request.contextPath}/register">Регистрация</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/recipe/new">Добавить рецепт</a>
                <a href="${pageContext.request.contextPath}/my-recipes">Мои рецепты</a>
                <c:if test="${sessionScope.user.admin}">
                    <a href="${pageContext.request.contextPath}/admin/recipes">Админка</a>
                </c:if>
                <%-- Выход меняет сессию, поэтому действие отправляется POST-формой. --%>
                <form action="${pageContext.request.contextPath}/logout" method="post">
                    <button type="submit">Выйти</button>
                </form>
            </c:otherwise>
        </c:choose>
    </nav>
</header>
