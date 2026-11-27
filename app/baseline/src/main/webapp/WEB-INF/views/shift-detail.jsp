<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Schicht <c:out value="${shift.id}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=3">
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
    <h1>Schicht <c:out value="${shift.id}"/></h1>

    <dl class="detail">
        <dt>Team</dt>
        <dd><c:out value="${shift.teamKey}"/></dd>
        <dt>Person</dt>
        <dd><c:out value="${shift.assigneeName}"/></dd>
        <dt>Art</dt>
        <dd><c:out value="${shift.kind}"/></dd>
        <dt>Status</dt>
        <dd><c:out value="${shift.status}"/></dd>
        <dt>Team-Zeit</dt>
        <dd>
            <span data-test="start-team"><c:out value="${shift.start}"/></span>
            –
            <span data-test="end-team"><c:out value="${shift.end}"/></span>
        </dd>
    </dl>

    <p>
        <a href="${pageContext.request.contextPath}/api/shifts/${shift.id}/ical">Kalender-Export</a>
        <c:if test="${shift.editable}">
            · <a data-test="btn-edit" href="${pageContext.request.contextPath}/shifts/${shift.id}/edit">Bearbeiten</a>
        </c:if>
    </p>

    <c:if test="${shift.editable && shift.status == 'planned'}">
        <form class="inline" method="post" action="${pageContext.request.contextPath}/shifts/${shift.id}/confirm">
            <button type="submit" data-test="btn-confirm">Bestätigen</button>
        </form>
    </c:if>
</main>
</body>
</html>
