<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="site" tagdir="/WEB-INF/tags" %>
<%-- Собственный tag-файл с атрибутом и телом, как в видео (1:15:42).
     https://www.youtube.com/watch?v=IStRiOTzFjc&t=4542s
     jsp:doBody вставляет содержимое конкретной страницы внутрь общего каркаса. --%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> — Книга рецептов</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<site:navigation/>
<main>
    <jsp:doBody/>
</main>
</body>
</html>
