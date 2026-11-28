<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div class="modal-backdrop" id="shift-dialog" hidden
     data-date="<c:out value="${dialogDate}"/>"
     data-team="<c:out value="${dialogTeam}"/>"
     data-me="${me.id}"
     data-me-team="${me.teamKey}"
     data-context="${pageContext.request.contextPath}">
    <div class="modal">
        <h2>Neue Schicht</h2>
        <form id="shift-dialog-form">
            <label>Team
                <select id="shift-dialog-team">
                    <c:forEach items="${dialogTeams}" var="team">
                        <option value="${team.key}"
                                <c:if test="${team.key == dialogTeam}">selected</c:if>>
                            <c:out value="${team.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>Person
                <select id="shift-dialog-person">
                    <c:forEach items="${users}" var="candidate">
                        <c:if test="${candidate.active}">
                            <option value="${candidate.id}"
                                    data-team="${candidate.teamKey}"
                                    data-role="${candidate.role}"
                                    <c:if test="${candidate.id == me.id}">selected</c:if>>
                                <c:out value="${candidate.name}"/> (<c:out value="${candidate.teamKey}"/>)
                            </option>
                        </c:if>
                    </c:forEach>
                </select>
            </label>
            <div class="form-row">
                <label>Start (Datum)
                    <input type="date" id="shift-dialog-start-date"
                           value="<c:out value="${dialogDate}"/>">
                </label>
                <label>Start (Zeit)
                    <input type="time" id="shift-dialog-start-time" step="60">
                </label>
            </div>
            <div class="form-row">
                <label>Ende (Datum)
                    <input type="date" id="shift-dialog-end-date"
                           value="<c:out value="${dialogDate}"/>">
                </label>
                <label>Ende (Zeit)
                    <input type="time" id="shift-dialog-end-time" step="60">
                </label>
            </div>
            <p class="error" id="shift-dialog-error" data-test="dialog-error" hidden></p>
            <div class="modal-actions">
                <button type="button" class="button secondary" onclick="closeShiftDialog()">Abbrechen</button>
                <button type="submit" class="button" data-test="dialog-save">Speichern</button>
            </div>
        </form>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/shift-dialog.js?v=1"></script>
