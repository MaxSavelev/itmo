<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Проверка попадания точки</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/styles.css?v=2">
    <script src="${pageContext.request.contextPath}/assets/point-check.js?v=3" defer></script>
</head>
<body>
<main class="page">
    <header class="page-header">
        <h1>Проверка попадания точки</h1>
        <p>Савельев Максим Сергеевич</p>
        <p>Группа: P3208</p>
        <p>Вариант: ${initParam.variantNumber}</p>
    </header>

    <div class="workspace">
        <section class="graph-panel">
            <canvas id="graph" width="400" height="400">
                Для проверки точки используйте форму.
            </canvas>
            <p class="hint">Выберите R и нажмите на график, чтобы проверить точку.</p>
            <p id="graph-status" class="feedback"></p>
        </section>

        <section class="form-panel">
            <form id="point-form" action="<c:url value='/controller'/>" method="post" novalidate>
                <fieldset>
                    <legend>Координата X</legend>
                    <label for="x-input">Выберите X</label>
                    <select id="x-input" name="x" required>
                        <option value="">—</option>
                        <c:forEach var="index" begin="0" end="8">
                            <c:set var="x" value="${index - 3}"/>
                            <option value="${x}"<c:if test="${not empty param.x and param.x eq x.toString()}"> selected</c:if>>${x}</option>
                        </c:forEach>
                    </select>
                </fieldset>

                <fieldset>
                    <legend>Координата Y</legend>
                    <label for="y-input">Введите Y строго между −5 и 3</label>
                    <input id="y-input" name="y" inputmode="decimal" maxlength="32"
                           placeholder="−5 < Y < 3" required
                           value="<c:out value='${param.y}'/>">
                </fieldset>

                <fieldset class="choice-fieldset">
                    <legend>Радиус R</legend>
                    <input id="r-input" name="r" type="hidden" value="${requestScope.selectedRadius}">
                    <div class="radius-options">
                        <c:forEach var="radius" begin="1" end="5">
                            <button type="button" data-radius="${radius}"
                                    aria-pressed="${requestScope.selectedRadius eq radius}">${radius}</button>
                        </c:forEach>
                    </div>
                </fieldset>

                <button id="check-button">Проверить</button>
                <p id="request-error" class="feedback error">${requestScope.error}</p>
            </form>
        </section>
    </div>

    <section class="history-panel">
        <h2>Результаты</h2>
        <%@ include file="history.jspf" %>
    </section>
</main>
</body>
</html>
