<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=6">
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

<main class="wide">
    <div class="day-top">
        <div>
            <p class="eyebrow">Dashboard</p>
            <h1>Jetzt im Dienst</h1>
        </div>
        <c:if test="${canCreate}">
            <button type="button" class="button" data-test="btn-new"
                    onclick="openShiftDialog()">Neue Schicht</button>
        </c:if>
    </div>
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
                                    <span class="muted"><c:out value="${shift.start}"/>–<c:out value="${shift.end}"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:forEach>
    </div>

    <section class="dashboard-week">
        <div class="section-head">
            <h2>Diese Woche</h2>
            <span class="muted small">Woche in <c:out value="${weekZone}"/></span>
        </div>
        <div class="dash-week-wrap">
            <table class="dash-week">
                <thead>
                <tr>
                    <th>Team</th>
                    <c:forEach items="${weekDays}" var="day">
                        <th class="${day.today ? 'is-today' : ''}">
                            <a href="${ctx}/shifts/day?date=${day.date}&team=all&zone=${weekZone}">
                                <span><c:out value="${day.weekday}"/></span>
                                <strong><c:out value="${day.dayNumber}"/></strong>
                            </a>
                        </th>
                    </c:forEach>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${weekRows}" var="row">
                    <tr>
                        <th>
                            <span class="team-dot team-${row.team.key}"></span>
                            <c:out value="${row.team.name}"/>
                        </th>
                        <c:forEach items="${row.cells}" var="bars">
                            <td>
                                <c:forEach items="${bars}" var="bar">
                                    <a class="dash-shift team-${bar.shift.teamKey}"
                                       href="${ctx}/shifts/${bar.shift.id}${bar.editable ? '/edit' : ''}">
                                        <span class="dash-shift-time"><c:out value="${bar.timeLabel}"/></span>
                                        <span class="dash-shift-person"><c:out value="${bar.person}"/></span>
                                    </a>
                                </c:forEach>
                                <c:if test="${empty bars}">
                                    <span class="muted small">frei</span>
                                </c:if>
                            </td>
                        </c:forEach>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</main>
<jsp:include page="/WEB-INF/views/shift-dialog.jsp"/>
</body>
</html>
