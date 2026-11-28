<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · <c:out value="${dateLabel}"/></title>
    <link rel="stylesheet" href="${ctx}/css/style.css?v=6">
</head>
<body>
<header class="topbar">
    <strong class="brand">Shiftboard</strong>
    <nav>
        <a href="${ctx}/dashboard">Dashboard</a>
        <a href="${ctx}/shifts">Liste</a>
        <a class="active" href="${ctx}/shifts/day">Tag</a>
        <a href="${ctx}/shifts/week">Woche</a>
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
            <p class="eyebrow">Tagesansicht</p>
            <h1><c:out value="${dateLabel}"/></h1>
            <p class="muted">
                <c:choose>
                    <c:when test="${zoneMode == 'team'}">Jede Zeile in der lokalen Zeit ihres Teams.</c:when>
                    <c:otherwise>Gemeinsame Achse: <strong><c:out value="${displayZone}"/></strong> · teamübergreifende Überlappungen sind sichtbar.</c:otherwise>
                </c:choose>
            </p>
        </div>
        <c:if test="${canCreate}">
            <button type="button" class="button" data-test="btn-new" onclick="openShiftDialog()">Neue Schicht</button>
        </c:if>
    </div>

    <div class="day-controls">
        <form class="day-form" method="get" action="${ctx}/shifts/day">
            <label>Datum
                <input type="date" name="date" value="<c:out value="${date}"/>"
                       onchange="this.form.submit()">
            </label>
            <label>Team
                <select name="team" onchange="this.form.submit()">
                    <option value="all" <c:if test="${selectedTeam == 'all'}">selected</c:if>>Alle Teams</option>
                    <c:forEach items="${teams}" var="t">
                        <option value="${t.key}" <c:if test="${t.key == selectedTeam}">selected</c:if>>
                            <c:out value="${t.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>Zeitzone
                <select name="zone" onchange="this.form.submit()">
                    <option value="team" <c:if test="${zoneMode == 'team'}">selected</c:if>>Team-Zeit (lokal)</option>
                    <option value="Europe/Zurich" <c:if test="${zoneMode == 'Europe/Zurich'}">selected</c:if>>Gemeinsam: Zürich</option>
                    <option value="UTC" <c:if test="${zoneMode == 'UTC'}">selected</c:if>>Gemeinsam: UTC</option>
                    <option value="Asia/Singapore" <c:if test="${zoneMode == 'Asia/Singapore'}">selected</c:if>>Gemeinsam: Singapur</option>
                    <option value="America/Denver" <c:if test="${zoneMode == 'America/Denver'}">selected</c:if>>Gemeinsam: Denver</option>
                </select>
            </label>
        </form>
        <div class="day-nav">
            <a class="icon-button" title="Vorheriger Tag"
               href="${ctx}/shifts/day?date=${prevDate}&team=${selectedTeam}&zone=${zoneMode}">←</a>
            <a class="icon-button" title="Heute"
               href="${ctx}/shifts/day?date=${today}&team=${selectedTeam}&zone=${zoneMode}">Heute</a>
            <a class="icon-button" title="Nächster Tag"
               href="${ctx}/shifts/day?date=${nextDate}&team=${selectedTeam}&zone=${zoneMode}">→</a>
        </div>
    </div>

    <div class="day-strip">
        <c:forEach items="${weekDays}" var="d">
            <a class="day-chip ${d.selected ? 'selected' : ''} ${d.today ? 'is-today' : ''}"
               href="${ctx}/shifts/day?date=${d.date}&team=${selectedTeam}&zone=${zoneMode}">
                <span><c:out value="${d.weekday}"/></span>
                <strong><c:out value="${d.dayNumber}"/></strong>
            </a>
        </c:forEach>
    </div>

    <section class="day-card">
        <div class="day-card-head">
            <div>
                <h2><c:out value="${dateLabel}"/></h2>
                <p class="muted"><c:out value="${totalShifts}"/> Schichten in <c:out value="${teamRows.size()}"/> Teams</p>
                <p class="muted small drag-hint">
                    Ziehen = verschieben, auch angeschnittene Schichten ·
                    an den Klammern <span class="kbd">[</span> / <span class="kbd">]</span> ziehen = Start/Ende ändern
                </p>
            </div>
            <div class="legend">
                <span class="legend-title">Team</span>
                <span><i class="swatch team-zurich"></i>Zürich</span>
                <span><i class="swatch team-singapore"></i>Singapur</span>
                <span><i class="swatch team-denver"></i>Denver</span>
            </div>
        </div>

        <div class="day-scroll">
            <div class="timeline" data-date="${date}" data-zone="${zoneMode}" data-display-zone="${displayZone}" data-context="${ctx}">
                <div class="timeline-head">
                    <div class="timeline-corner">Team</div>
                    <div class="timeline-hours">
                        <c:forEach begin="0" end="24" step="2" var="hour">
                            <span class="hour-label ${hour == 0 ? 'first' : ''} ${hour == 24 ? 'last' : ''}"
                                  style="left:${hour * 100 / 24}%;">
                                <c:if test="${hour < 10}">0</c:if><c:out value="${hour}"/>:00
                            </span>
                        </c:forEach>
                        <c:if test="${showNow}">
                            <span class="now-marker" style="left:${nowPercent}%;">Jetzt</span>
                        </c:if>
                    </div>
                </div>

                <c:forEach items="${teamRows}" var="row">
                    <div class="team-row team-${row.team.key}">
                        <div class="team-label">
                            <span class="team-dot team-${row.team.key}"></span>
                            <div>
                                <strong><c:out value="${row.team.name}"/></strong>
                                <span><c:out value="${row.zone}"/></span>
                                <small><c:out value="${row.count}"/> Schichten</small>
                            </div>
                        </div>
                        <div class="team-track" style="height:${row.trackHeight}px;">
                            <c:if test="${showNow}">
                                <span class="now-line" style="left:${nowPercent}%;"></span>
                            </c:if>
                            <c:forEach items="${row.bars}" var="bar">
                                <c:set var="canDrag" value="${bar.movable}"/>
                                <a class="day-bar team-${bar.shift.teamKey} ${canDrag ? 'can-drag' : ''}"
                                   data-test="day-bar"
                                   data-shift-id="${bar.shift.id}"
                                   data-team="${bar.shift.teamKey}"
                                   data-assignee="${bar.shift.assigneeId}"
                                   data-start="<c:out value="${bar.shift.start}"/>"
                                   data-end="<c:out value="${bar.shift.end}"/>"
                                   data-start-minute="${bar.startMinute}"
                                   data-end-minute="${bar.endMinute}"
                                   data-full-start-minute="${bar.fullStartMinute}"
                                   data-full-end-minute="${bar.fullEndMinute}"
                                   data-full-segment="${bar.fullSegment}"
                                   data-team-zone="${row.zone}"
                                   draggable="false"
                                   style="left:${bar.startMinute * 100 / 1440}%; width:${(bar.endMinute - bar.startMinute) * 100 / 1440}%; top:${bar.lane * 38 + 4}px;"
                                   title="${bar.person} · ${bar.timeLabel}"
                                   href="${ctx}/shifts/${bar.shift.id}${bar.editable ? '/edit' : ''}">
                                    <c:if test="${bar.resizeStart}">
                                        <span class="bar-handle bar-handle-start" title="Startzeit ändern"
                                              aria-hidden="true"></span>
                                    </c:if>
                                    <span class="day-bar-person"><c:out value="${bar.person}"/></span>
                                    <span class="day-bar-time"><c:out value="${bar.segmentLabel}"/></span>
                                    <c:if test="${bar.resizeEnd}">
                                        <span class="bar-handle bar-handle-end" title="Endzeit ändern"
                                              aria-hidden="true"></span>
                                    </c:if>
                                </a>
                            </c:forEach>
                            <c:if test="${row.count == 0}">
                                <span class="day-empty">Keine Schichten</span>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>
</main>
<jsp:include page="/WEB-INF/views/shift-dialog.jsp"/>
<script src="${ctx}/js/day-drag.js?v=3"></script>
</body>
</html>
