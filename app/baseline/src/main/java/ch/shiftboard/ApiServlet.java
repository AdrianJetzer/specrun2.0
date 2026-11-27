package ch.shiftboard;

import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ApiServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        try {
            if ("/login".equals(path)) {
                if (!"POST".equals(req.getMethod())) {
                    methodNotAllowed(resp);
                    return;
                }
                login(req, resp);
                return;
            }

            if (!SessionAuth.requireApiLogin(req, resp)) {
                return;
            }

            if ("/logout".equals(path)) {
                if (!"POST".equals(req.getMethod())) {
                    methodNotAllowed(resp);
                    return;
                }
                SessionAuth.logout(req);
                Json.write(resp, 200, ok());
                return;
            }
            if ("/me".equals(path) && "GET".equals(req.getMethod())) {
                Json.write(resp, 200, userJson(SessionAuth.currentUser(req)));
                return;
            }
            if ("/teams".equals(path) && "GET".equals(req.getMethod())) {
                List<Map<String, Object>> teams = new ArrayList<Map<String, Object>>();
                for (Team team : TeamDao.all()) {
                    teams.add(teamJson(team));
                }
                Map<String, Object> root = new LinkedHashMap<String, Object>();
                root.put("teams", teams);
                Json.write(resp, 200, root);
                return;
            }
            if ("/shifts/copy-week".equals(path)) {
                if (!"POST".equals(req.getMethod())) {
                    methodNotAllowed(resp);
                    return;
                }
                copyWeek(req, resp);
                return;
            }
            if (path.startsWith("/shifts")) {
                shifts(req, resp, path);
                return;
            }
            if (path.startsWith("/users/") && path.endsWith("/deactivate")) {
                if (!"POST".equals(req.getMethod())) {
                    methodNotAllowed(resp);
                    return;
                }
                deactivate(req, resp, path);
                return;
            }
            Json.error(resp, 404, "not_found", "Unbekannter Endpunkt.");
        } catch (InvalidShift e) {
            Json.error(resp, 422, "invalid_shift", e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error", e);
            Json.error(resp, 500, "internal_error", "Datenbankfehler.");
        } catch (DateTimeParseException e) {
            Json.error(resp, 422, "invalid_shift", "Datum oder Zeit ist ungültig.");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Unexpected error", e);
            Json.error(resp, 500, "internal_error", "Unerwarteter Fehler.");
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        JsonObject body = Json.body(req);
        String email = Json.string(body, "email");
        String password = Json.string(body, "password");
        User user = email == null ? null : UserDao.byEmail(email);
        if (user == null || !user.active || password == null || !Passwords.matches(password, user.passwordHash)) {
            Json.error(resp, 401, "bad_credentials", "E-Mail oder Passwort ist falsch.");
            return;
        }
        SessionAuth.login(req, user);
        Json.write(resp, 200, userJson(user));
    }

    private void shifts(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException, SQLException {
        String method = req.getMethod();
        if ("/shifts".equals(path)) {
            if ("GET".equals(method)) {
                listShifts(req, resp);
                return;
            }
            if ("POST".equals(method)) {
                createShift(req, resp);
                return;
            }
            methodNotAllowed(resp);
            return;
        }

        String rest = path.substring("/shifts/".length());
        String[] parts = rest.split("/");
        if (parts.length == 0 || parts[0].isEmpty()) {
            Json.error(resp, 404, "not_found", "Unbekannte Schicht.");
            return;
        }
        long id;
        try {
            id = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            Json.error(resp, 404, "not_found", "Unbekannte Schicht.");
            return;
        }

        if (parts.length == 1 && "GET".equals(method)) {
            Shift shift = ShiftDao.byId(id);
            if (shift == null) {
                Json.error(resp, 404, "not_found", "Schicht nicht gefunden.");
                return;
            }
            Json.write(resp, 200, shiftJson(shift));
            return;
        }
        if (parts.length == 1 && "PUT".equals(method)) {
            updateShift(req, resp, id);
            return;
        }
        if (parts.length == 2 && "confirm".equals(parts[1]) && "POST".equals(method)) {
            Shift shift = ShiftDao.byId(id);
            if (shift == null) {
                Json.error(resp, 404, "not_found", "Schicht nicht gefunden.");
                return;
            }
            Json.write(resp, 200, shiftJson(ShiftDao.confirm(id)));
            return;
        }
        if (parts.length == 2 && "ical".equals(parts[1]) && "GET".equals(method)) {
            Shift shift = ShiftDao.byId(id);
            if (shift == null) {
                Json.error(resp, 404, "not_found", "Schicht nicht gefunden.");
                return;
            }
            resp.setStatus(200);
            resp.setContentType("text/calendar;charset=UTF-8");
            resp.getWriter().write(Ical.render(shift));
            return;
        }
        methodNotAllowed(resp);
    }

    private void listShifts(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        String team = req.getParameter("team");
        if (team != null && !team.isEmpty() && !AppConfig.isKnownTeam(team)) {
            throw new InvalidShift("Unbekanntes Team.");
        }
        String from = req.getParameter("from");
        String to = req.getParameter("to");
        if (from != null && !from.isEmpty()) {
            LocalDate.parse(from);
        }
        if (to != null && !to.isEmpty()) {
            LocalDate.parse(to);
        }
        List<Map<String, Object>> shifts = new ArrayList<Map<String, Object>>();
        for (Shift shift : ShiftDao.list(team, from, to)) {
            shifts.add(shiftJson(shift));
        }
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("shifts", shifts);
        Json.write(resp, 200, root);
    }

    private void createShift(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        ShiftInput input = readShiftInput(req);
        Shift shift = ShiftDao.create(input.teamId, input.assigneeId, input.kind, input.start, input.end);
        // The old code logs the person from the legacy helper. That helper
        // prefers a request parameter over the session; it must not be used
        // for permissions.
        User legacy = SessionAuth.legacyCurrent(req);
        LOG.info("shift " + shift.id + " created for " + (legacy == null ? "?" : legacy.email));
        Json.write(resp, 201, shiftJson(shift));
    }

    private void updateShift(HttpServletRequest req, HttpServletResponse resp, long id)
            throws IOException, SQLException {
        Shift existing = ShiftDao.byId(id);
        if (existing == null) {
            Json.error(resp, 404, "not_found", "Schicht nicht gefunden.");
            return;
        }
        ShiftInput input = readShiftInput(req);
        Json.write(resp, 200,
                shiftJson(ShiftDao.updateAllFields(id, input.teamId, input.assigneeId, input.kind,
                        input.start, input.end)));
    }

    private ShiftInput readShiftInput(HttpServletRequest req) throws IOException, SQLException {
        JsonObject body = Json.body(req);
        String teamKey = Json.string(body, "team");
        Long assigneeId = Json.longValue(body, "assignee");
        String kind = Json.string(body, "kind");
        String start = Json.string(body, "start");
        String end = Json.string(body, "end");

        Team team = teamKey == null ? null : TeamDao.byKey(teamKey);
        if (team == null) {
            throw new InvalidShift("Unbekanntes Team.");
        }
        if (assigneeId == null) {
            throw new InvalidShift("Die Person fehlt.");
        }
        if (!"business".equals(kind) && !"primary".equals(kind) && !"secondary".equals(kind)) {
            throw new InvalidShift("Unbekannte Schichtart.");
        }
        if (start == null || end == null) {
            throw new InvalidShift("Start und Ende sind erforderlich.");
        }
        LocalDate.parse(start.substring(0, Math.min(10, start.length())));
        TimeUtil.parseLocal(start);
        TimeUtil.parseLocal(end);
        if (!TimeUtil.endAfterStart(start, end)) {
            throw new InvalidShift("Ende liegt vor dem Start.");
        }
        ShiftInput input = new ShiftInput();
        input.teamId = team.id;
        input.assigneeId = assigneeId;
        input.kind = kind;
        input.start = start;
        input.end = end;
        return input;
    }

    private void copyWeek(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        JsonObject body = Json.body(req);
        String teamKey = Json.string(body, "team");
        String fromWeek = Json.string(body, "from_week");
        if (teamKey == null || !AppConfig.isKnownTeam(teamKey)) {
            throw new InvalidShift("Unbekanntes Team.");
        }
        if (fromWeek == null) {
            throw new InvalidShift("Die Woche fehlt.");
        }
        LocalDate week = LocalDate.parse(fromWeek);
        int copied = ShiftDao.copyWeek(teamKey, week);
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("copied", copied);
        Json.write(resp, 201, root);
    }

    private void deactivate(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException, SQLException {
        String rest = path.substring("/users/".length(), path.length() - "/deactivate".length());
        long id;
        try {
            id = Long.parseLong(rest);
        } catch (NumberFormatException e) {
            Json.error(resp, 404, "not_found", "Person nicht gefunden.");
            return;
        }
        int reassigned = ShiftDao.deactivate(id);
        if (reassigned < 0) {
            Json.error(resp, 404, "not_found", "Person nicht gefunden.");
            return;
        }
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("reassigned", reassigned);
        Json.write(resp, 200, root);
    }

    private Map<String, Object> shiftJson(Shift shift) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", shift.id);
        map.put("team", shift.teamKey);
        map.put("assignee", shift.assigneeId);
        map.put("kind", shift.kind);
        map.put("status", shift.status);
        map.put("start", shift.start);
        map.put("end", shift.end);
        return map;
    }

    private Map<String, Object> userJson(User user) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", user.id);
        map.put("name", user.name);
        map.put("team", user.teamKey);
        map.put("role", user.role);
        return map;
    }

    private Map<String, Object> teamJson(Team team) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", team.id);
        map.put("key", team.key);
        map.put("name", team.name);
        map.put("zone", team.zone);
        return map;
    }

    private Map<String, Object> ok() {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("ok", true);
        return map;
    }

    private void methodNotAllowed(HttpServletResponse resp) throws IOException {
        Json.error(resp, 405, "method_not_allowed", "Methode nicht erlaubt.");
    }

    private static class ShiftInput {
        long teamId;
        Long assigneeId;
        String kind;
        String start;
        String end;
    }

    private static class InvalidShift extends RuntimeException {
        InvalidShift(String message) {
            super(message);
        }
    }
}
