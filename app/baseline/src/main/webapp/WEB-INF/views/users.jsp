<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Personen</title>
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

<main>
    <h1>Personen</h1>
    <c:if test="${param.error == 'target_required'}">
        <div class="error" data-test="form-error">Diese Person hat noch kommende Schichten. Bitte eine Person auswählen.</div>
    </c:if>
    <c:if test="${param.error == 'target_invalid'}">
        <div class="error" data-test="form-error">Die gewählte Person ist nicht aktiv oder gehört nicht zum Team.</div>
    </c:if>
    <table class="list">
        <thead>
        <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Team</th>
            <th>Rolle</th>
            <th>Status</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${users}" var="user">
            <tr>
                <td><c:out value="${user.id}"/></td>
                <td><c:out value="${user.name}"/></td>
                <td><c:out value="${user.teamKey}"/></td>
                <td><c:out value="${user.role}"/></td>
                <td><c:out value="${user.active ? 'aktiv' : 'inaktiv'}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${!user.active}">
                            <c:if test="${canActivate}">
                                <form class="inline" method="post"
                                      action="${pageContext.request.contextPath}/users/${user.id}/activate">
                                    <button type="submit" data-test="btn-activate">Aktivieren</button>
                                </form>
                            </c:if>
                        </c:when>
                        <c:when test="${canDeactivate && user.admin && activeAdmins <= 1}">
                            <span class="muted small">letzter Admin</span>
                        </c:when>
                        <c:when test="${canDeactivate && user.upcoming > 0}">
                            <button type="button" data-test="btn-deactivate"
                                    data-user-id="${user.id}"
                                    data-user-name="<c:out value="${user.name}"/>"
                                    data-team="${user.teamKey}"
                                    data-upcoming="${user.upcoming}"
                                    data-lead-id="${user.leadId}"
                                    onclick="openDeactivateDialog(this)">Deaktivieren</button>
                        </c:when>
                        <c:when test="${canDeactivate}">
                            <form class="inline" method="post"
                                  action="${pageContext.request.contextPath}/users/${user.id}/deactivate">
                                <button type="submit" data-test="btn-deactivate">Deaktivieren</button>
                            </form>
                        </c:when>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>

<div class="modal-backdrop" id="deactivate-dialog" hidden
     data-context="${pageContext.request.contextPath}">
    <div class="modal">
        <h2>Person deaktivieren</h2>
        <p id="deactivate-message" class="muted"></p>
        <form method="post" id="deactivate-form">
            <label>Schichten übergeben an
                <select name="target" id="deactivate-target">
                    <c:forEach items="${users}" var="candidate">
                        <c:if test="${candidate.active}">
                            <option value="${candidate.id}" data-team="${candidate.teamKey}">
                                <c:out value="${candidate.name}"/> (<c:out value="${candidate.teamKey}"/>)
                            </option>
                        </c:if>
                    </c:forEach>
                </select>
            </label>
            <div class="modal-actions">
                <button type="button" class="button secondary" onclick="closeDeactivateDialog()">Abbrechen</button>
                <button type="submit" class="button" id="deactivate-submit">Deaktivieren und übergeben</button>
            </div>
        </form>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/users.js?v=1"></script>
</body>
</html>
