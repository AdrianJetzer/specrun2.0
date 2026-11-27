<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="de">
<head>
    <meta charset="utf-8">
    <title>Shiftboard · Anmeldung</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=3">
</head>
<body class="login-page">
<main class="login-box">
    <h1>Shiftboard</h1>
    <p class="muted">Bereitschaftsplanung für Zürich, Singapur und Denver.</p>

    <c:if test="${not empty error}">
        <div class="error" data-test="form-error"><c:out value="${error}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="email">E-Mail</label>
        <input id="email" name="email" type="email" value="<c:out value="${email}"/>" required autofocus>
        <label for="password">Passwort</label>
        <input id="password" name="password" type="password" required>
        <button type="submit">Anmelden</button>
    </form>
</main>
</body>
</html>
