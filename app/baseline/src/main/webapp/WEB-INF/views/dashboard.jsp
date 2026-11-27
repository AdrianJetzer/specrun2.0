<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Dashboard</title>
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
    <h1>Jetzt im Dienst</h1>
    <div class="team-grid">
        <c:forEach items="${teams}" var="entry">
            <section class="card ${entry.team.key == me.teamKey ? 'current-zone' : ''}">
                <div class="card-title">
                    <h2><c:out value="${entry.team.name}"/></h2>
                    <c:if test="${entry.team.key == me.teamKey}">
                        <span class="zone-badge" data-test="current-zone">Deine Zone</span>
                    </c:if>
                </div>
                <p class="muted">Team-Zeit: <c:out value="${entry.now}"/></p>
                <c:choose>
                    <c:when test="${empty entry.onDuty}">
                        <p class="muted" data-test="on-duty-empty">Niemand im Dienst.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="duty-list">
                            <c:forEach items="${entry.onDuty}" var="shift">
                                <li data-test="on-duty">
                                    <strong><c:out value="${shift.assigneeName}"/></strong>
                                    <span class="badge"><c:out value="${shift.kind}"/></span>
                                    <span class="muted"><c:out value="${shift.start}"/>–<c:out value="${shift.end}"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:forEach>
    </div>
</main>
</body>
</html>
