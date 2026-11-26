<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- POST-форма email и пароля из видео (3:00:11).
     https://www.youtube.com/watch?v=IStRiOTzFjc&t=10811s
     Подставляем только email. Пароль после ошибки пользователь вводит заново. --%>
<site:layout title="${registration ? 'Регистрация' : 'Вход'}">
    <h1>${registration ? 'Регистрация' : 'Вход'}</h1>
    <%-- После регистрации контроллер делает redirect на GET с отметкой registered. --%>
    <c:if test="${!registration && param.registered == '1'}">
        <p>Аккаунт создан. Теперь войдите.</p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="error" role="alert"><c:out value="${error}"/></p>
    </c:if>
    <%-- Признак registration задаёт контроллер из URL. hidden-поля с ролью или паролем здесь не нужны. --%>
    <form method="post" action="${pageContext.request.contextPath}${registration ? '/register' : '/login'}">
        <p>
            <label for="email">Email</label>
            <input id="email" type="email" name="email" autocomplete="email" maxlength="150" required
                   value="<c:out value='${email}'/>">
        </p>
        <p>
            <label for="password">Пароль</label>
            <input id="password" type="password" name="password" maxlength="128" required
                   autocomplete="${registration ? 'new-password' : 'current-password'}"
                   <c:if test="${registration}">minlength="8"</c:if>>
        </p>
        <button type="submit">${registration ? 'Зарегистрироваться' : 'Войти'}</button>
    </form>
</site:layout>
