<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Schichten</title>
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
    <div class="page-head">
        <h1>Schichten</h1>
        <c:if test="${canCreate}">
            <a class="button" data-test="btn-new" href="${pageContext.request.contextPath}/shifts/new">Neue Schicht</a>
        </c:if>
    </div>

    <form class="filter" method="get" action="${pageContext.request.contextPath}/shifts">
        <label>Team
            <select name="team">
                <option value="">Alle</option>
                <c:forEach items="${teams}" var="team">
                    <option value="${team.key}" <c:if test="${team.key == selectedTeam}">selected</c:if>>
                        <c:out value="${team.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>
        <label>Woche
            <input type="date" name="week" value="<c:out value="${selectedWeek}"/>">
        </label>
        <button type="submit">Filtern</button>
    </form>

    <c:if test="${canCopyWeek}">
        <form class="inline" method="post" action="${pageContext.request.contextPath}/shifts/copy-week">
            <input type="hidden" name="team" value="<c:out value="${empty selectedTeam ? me.teamKey : selectedTeam}"/>">
            <input type="hidden" name="from_week" value="<c:out value="${copyWeek}"/>">
            <button type="submit" data-test="btn-copy-week">Woche kopieren</button>
        </form>
    </c:if>

    <table class="list">
        <thead>
        <tr>
            <th>ID</th>
            <th>Team</th>
            <th>Person</th>
            <th>Art</th>
            <th>Status</th>
            <th>Start</th>
            <th>Ende</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${shifts}" var="shift">
            <tr data-test="shift-row">
                <td><a href="${pageContext.request.contextPath}/shifts/${shift.id}"><c:out value="${shift.id}"/></a></td>
                <td><c:out value="${shift.teamKey}"/></td>
                <td><c:out value="${shift.assigneeName}"/></td>
                <td><c:out value="${shift.kind}"/></td>
                <td><c:out value="${shift.status}"/></td>
                <td><c:out value="${shift.start}"/></td>
                <td><c:out value="${shift.end}"/></td>
                <td>
                    <c:if test="${shift.editable}">
                        <a data-test="btn-edit" href="${pageContext.request.contextPath}/shifts/${shift.id}/edit">Bearbeiten</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
