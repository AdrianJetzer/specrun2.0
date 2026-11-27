<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Schicht <c:out value="${mode == 'new' ? 'neu' : shift.id}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<header class="topbar">
    <strong>Shiftboard</strong>
    <nav>
        <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/shifts">Liste</a>
        <a href="${pageContext.request.contextPath}/shifts/day">Tag</a>
        <a href="${pageContext.request.contextPath}/shifts/week">Woche</a>
        <c:if test="${me.admin}">
            <a href="${pageContext.request.contextPath}/users">Personen</a>
        </c:if>
        <span class="who"><c:out value="${me.name}"/> · <c:out value="${me.teamName}"/></span>
        <a href="${pageContext.request.contextPath}/logout">Abmelden</a>
    </nav>
</header>

<main>
    <p><a href="${pageContext.request.contextPath}/shifts">← Zur Liste</a></p>
    <h1><c:out value="${mode == 'new' ? 'Neue Schicht' : 'Schicht bearbeiten'}"/></h1>

    <c:if test="${not empty error}">
        <div class="error" data-test="form-error"><c:out value="${error}"/></div>
    </c:if>

    <form class="stack" method="post"
          action="${pageContext.request.contextPath}/shifts/<c:out value="${mode == 'new' ? 'new' : shift.id}"/><c:if test="${mode == 'edit'}">/edit</c:if>">
        <label>Team
            <select name="team">
                <c:forEach items="${teams}" var="team">
                    <option value="${team.key}" <c:if test="${team.key == form.team}">selected</c:if>>
                        <c:out value="${team.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>

        <label>Person
            <select name="assignee">
                <c:forEach items="${users}" var="user">
                    <option value="${user.id}" <c:if test="${user.id == form.assignee}">selected</c:if>>
                        <c:out value="${user.name}"/> (<c:out value="${user.teamKey}"/>)
                    </option>
                </c:forEach>
            </select>
        </label>

        <label>Art
            <select name="kind">
                <option value="business" <c:if test="${form.kind == 'business'}">selected</c:if>>business</option>
                <option value="primary" <c:if test="${form.kind == 'primary'}">selected</c:if>>primary</option>
                <option value="secondary" <c:if test="${form.kind == 'secondary'}">selected</c:if>>secondary</option>
            </select>
        </label>

        <div class="form-row">
            <label>Start (Datum)
                <input type="date" name="start_date" value="<c:out value="${form.startDate}"/>">
            </label>
            <label>Start (Zeit)
                <input type="time" name="start_time" step="60" value="<c:out value="${form.startTime}"/>">
            </label>
        </div>
        <div class="form-row">
            <label>Ende (Datum)
                <input type="date" name="end_date" value="<c:out value="${form.endDate}"/>">
            </label>
            <label>Ende (Zeit)
                <input type="time" name="end_time" step="60" value="<c:out value="${form.endTime}"/>">
            </label>
        </div>
        <p class="muted small">Die Zeiten gelten in der lokalen Zeit des gewählten Teams.</p>

        <button type="submit">Speichern</button>
    </form>
</main>
</body>
</html>
