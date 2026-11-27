<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Woche</title>
    <link rel="stylesheet" href="${ctx}/css/style.css?v=2">
</head>
<body>
<header class="topbar">
    <strong class="brand">Shiftboard</strong>
    <nav>
        <a href="${ctx}/dashboard">Dashboard</a>
        <a href="${ctx}/shifts">Liste</a>
        <a href="${ctx}/shifts/day">Tag</a>
        <a class="active" href="${ctx}/shifts/week">Woche</a>
        <c:if test="${me.admin}">
            <a href="${ctx}/users">Personen</a>
        </c:if>
        <span class="who"><c:out value="${me.name}"/> · <c:out value="${me.teamName}"/></span>
        <a href="${ctx}/logout">Abmelden</a>
    </nav>
</header>

<main class="wide">
    <div class="day-top">
        <div>
            <p class="eyebrow">Wochenübersicht</p>
            <h1>Woche</h1>
            <p class="muted">
                <c:choose>
                    <c:when test="${zoneMode == 'team'}">Jede Karte in der lokalen Zeit ihres Teams.</c:when>
                    <c:otherwise>Gemeinsame Achse: <strong><c:out value="${displayZone}"/></strong>. Klick auf einen Tag öffnet die Tagesansicht.</c:otherwise>
                </c:choose>
            </p>
        </div>
        <c:if test="${canCreate}">
            <a class="button" data-test="btn-new" href="${ctx}/shifts/new">Neue Schicht</a>
        </c:if>
    </div>

    <div class="day-controls">
        <form class="day-form" method="get" action="${ctx}/shifts/week">
            <label>Team
                <select name="team">
                    <option value="all" <c:if test="${selectedTeam == 'all'}">selected</c:if>>Alle Teams</option>
                    <c:forEach items="${teams}" var="t">
                        <option value="${t.key}" <c:if test="${t.key == selectedTeam}">selected</c:if>>
                            <c:out value="${t.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>Woche
                <input type="date" name="week" value="<c:out value="${week}"/>">
            </label>
            <label>Zeitzone
                <select name="zone">
                    <option value="team" <c:if test="${zoneMode == 'team'}">selected</c:if>>Team-Zeit (lokal)</option>
                    <option value="Europe/Zurich" <c:if test="${zoneMode == 'Europe/Zurich'}">selected</c:if>>Gemeinsam: Zürich</option>
                    <option value="UTC" <c:if test="${zoneMode == 'UTC'}">selected</c:if>>Gemeinsam: UTC</option>
                    <option value="Asia/Singapore" <c:if test="${zoneMode == 'Asia/Singapore'}">selected</c:if>>Gemeinsam: Singapur</option>
                    <option value="America/Denver" <c:if test="${zoneMode == 'America/Denver'}">selected</c:if>>Gemeinsam: Denver</option>
                </select>
            </label>
            <button type="submit">Anzeigen</button>
        </form>
        <div class="day-nav">
            <a class="icon-button" href="${ctx}/shifts/week?team=${selectedTeam}&zone=${zoneMode}&week=${prevWeek}">← Vorherige</a>
            <a class="icon-button" href="${ctx}/shifts/week?team=${selectedTeam}&zone=${zoneMode}">Heute</a>
            <a class="icon-button" href="${ctx}/shifts/week?team=${selectedTeam}&zone=${zoneMode}&week=${nextWeek}">Nächste →</a>
        </div>
    </div>

    <div class="week-board">
        <c:forEach items="${weekBoard}" var="day">
            <section class="week-day-card ${day.today ? 'is-today' : ''}">
                <a class="week-day-head" href="${ctx}/shifts/day?date=${day.date}&team=${selectedTeam}&zone=${zoneMode}">
                    <span><c:out value="${day.weekday}"/></span>
                    <strong><c:out value="${day.dayNumber}"/></strong>
                    <small><c:out value="${day.count}"/> Schichten</small>
                </a>
                <div class="week-day-list">
                    <c:forEach items="${day.bars}" var="bar">
                        <a class="week-shift team-${bar.shift.teamKey} kind-${bar.kind}"
                           data-test="week-shift"
                           href="${ctx}/shifts/${bar.shift.id}${bar.editable ? '/edit' : ''}">
                            <span class="week-shift-time"><c:out value="${bar.timeLabel}"/></span>
                            <span class="week-shift-person"><c:out value="${bar.person}"/></span>
                            <span class="week-shift-team">
                                <i class="team-dot team-${bar.shift.teamKey}"></i>
                                <c:out value="${bar.shift.teamName}"/>
                            </span>
                        </a>
                    </c:forEach>
                    <c:if test="${day.count == 0}">
                        <span class="week-day-empty">frei</span>
                    </c:if>
                </div>
            </section>
        </c:forEach>
    </div>

    <div class="week-legend">
        <span class="legend-item"><span class="legend-swatch team-zurich"></span>Zürich</span>
        <span class="legend-item"><span class="legend-swatch team-singapore"></span>Singapur</span>
        <span class="legend-item"><span class="legend-swatch team-denver"></span>Denver</span>
        <span class="legend-item"><span class="legend-swatch business"></span>business</span>
        <span class="legend-item"><span class="legend-swatch primary"></span>primary</span>
        <span class="legend-item"><span class="legend-swatch secondary"></span>secondary</span>
        <span class="muted">Linker Rand = Team · Hintergrund = Art · Klick auf einen Tag zeigt die Zeitachse.</span>
    </div>
</main>
</body>
</html>
