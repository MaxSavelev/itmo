<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Результат проверки</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/styles.css">
</head>
<body>
<main class="page result-page">
    <header class="page-header">
        <h1>Результат проверки</h1>
    </header>

    <section class="history-panel">
        <h2>Проверенная точка</h2>
        <c:set var="check" value="${requestScope.result}"/>
        <div class="table-wrap">
            <table class="results">
                <thead>
                    <tr><th>X</th><th>Y</th><th>R</th><th>Результат</th></tr>
                </thead>
                <tbody>
                    <tr id="latest-result" data-x="${check.x}"
                        data-y="${check.y}" data-r="${check.r}" data-hit="${check.hit}">
                        <td>${check.x}</td>
                        <td>${check.y}</td>
                        <td>${check.r}</td>
                        <td class="${check.hit ? 'hit' : 'miss'}">${check.hit ? 'Попадание' : 'Промах'}</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <a class="return-link" href="<c:url value='/controller'/>">Вернуться к форме</a>
    </section>

    <section class="history-panel">
        <h2>История проверок</h2>
        <%@ include file="history.jspf" %>
    </section>
</main>
</body>
</html>
