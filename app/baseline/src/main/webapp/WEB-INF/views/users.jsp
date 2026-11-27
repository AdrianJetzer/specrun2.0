<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Personen</title>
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
    <h1>Personen</h1>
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
</body>
</html>
