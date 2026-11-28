package ch.shiftboard;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ShiftPageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if (!SessionAuth.requirePageLogin(req, resp)) {
                return;
            }
            String path = req.getPathInfo();
            if (path == null || "/".equals(path)) {
                list(req, resp);
                return;
            }
            if ("/day".equals(path)) {
                day(req, resp);
                return;
            }
            if ("/week".equals(path)) {
                week(req, resp);
                return;
            }
            if ("/new".equals(path)) {
                showForm(req, resp, null, "new");
                return;
            }
            if (path.endsWith("/edit")) {
                String idPart = path.substring(1, path.length() - "/edit".length());
                Shift shift = load(idPart);
                if (shift == null) {
                    resp.sendError(404);
                    return;
                }
                showForm(req, resp, shift, "edit");
                return;
            }
            Shift shift = load(path.substring(1));
            if (shift == null) {
                resp.sendError(404);
                return;
            }
            detail(req, resp, shift);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if (!SessionAuth.requirePageLogin(req, resp)) {
                return;
            }
            String path = req.getPathInfo();
            if ("/new".equals(path)) {
                saveNew(req, resp);
                return;
            }
            if ("/copy-week".equals(path)) {
                copyWeek(req, resp);
                return;
            }
            if (path != null && path.endsWith("/edit")) {
                String idPart = path.substring(1, path.length() - "/edit".length());
                saveEdit(req, resp, idPart);
                return;
            }
            if (path != null && path.endsWith("/confirm")) {
                String idPart = path.substring(1, path.length() - "/confirm".length());
                Shift shift = load(idPart);
                if (shift == null) {
                    resp.sendError(404);
                    return;
                }
                ShiftDao.confirm(shift.id);
                resp.sendRedirect(req.getContextPath() + "/shifts/" + shift.id);
                return;
            }
            resp.sendError(404);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        User me = SessionAuth.currentUser(req);
        String team = emptyToNull(req.getParameter("team"));
        String week = emptyToNull(req.getParameter("week"));
        String from = null;
        String to = null;
        String monday = null;
        if (week != null) {
            LocalDate date = LocalDate.parse(week);
            LocalDate mondayDate = date.with(DayOfWeek.MONDAY);
            monday = mondayDate.toString();
            from = monday;
            to = mondayDate.plusDays(6).toString();
        }
        List<Shift> shifts = ShiftDao.list(team, from, to);
        for (Shift shift : shifts) {
            if (shift.assigneeId != null) {
                User assignee = UserDao.byId(shift.assigneeId);
                shift.assigneeName = assignee == null ? null : assignee.name;
            }
            shift.editable = Role.canEdit(me, shift);
        }
        if (monday == null) {
            monday = AppClock.nowInTeam(me.teamKey).toLocalDate().with(DayOfWeek.MONDAY).toString();
        }
        req.setAttribute("teams", TeamDao.all());
        req.setAttribute("users", UserDao.all());
        req.setAttribute("dialogTeams", TeamDao.all());
        req.setAttribute("dialogDate", monday);
        req.setAttribute("dialogTeam", team == null ? me.teamKey : team);
        req.setAttribute("shifts", shifts);
        req.setAttribute("selectedTeam", team == null ? "" : team);
        req.setAttribute("selectedWeek", week == null ? "" : week);
        req.setAttribute("copyWeek", monday);
        req.setAttribute("canCreate", Role.canCreate(me));
        req.setAttribute("canCopyWeek", Role.canCopyWeek(me, team == null ? me.teamKey : team));
        req.setAttribute("me", me);
        req.getRequestDispatcher("/WEB-INF/views/shifts.jsp").forward(req, resp);
    }

    private void day(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        User me = SessionAuth.currentUser(req);
        String selectedTeam = emptyToNull(req.getParameter("team"));
        if (selectedTeam == null || (!"all".equals(selectedTeam) && !AppConfig.isKnownTeam(selectedTeam))) {
            selectedTeam = "all";
        }

        String zoneMode = emptyToNull(req.getParameter("zone"));
        if (zoneMode == null) {
            zoneMode = "Europe/Zurich";
        }
        ZoneId displayZone = null;
        if (!"team".equals(zoneMode)) {
            try {
                displayZone = ZoneId.of(zoneMode);
            } catch (RuntimeException e) {
                zoneMode = "Europe/Zurich";
                displayZone = ZoneId.of(zoneMode);
            }
        }

        ZoneId nowZone = displayZone == null ? AppConfig.zoneIdForTeam(me.teamKey) : displayZone;
        LocalDate today = AppClock.nowIn(nowZone).toLocalDate();
        LocalDate date;
        String dateParam = emptyToNull(req.getParameter("date"));
        try {
            date = dateParam == null ? today : LocalDate.parse(dateParam);
        } catch (DateTimeParseException e) {
            date = today;
        }
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        int dayIndex = (int) ChronoUnit.DAYS.between(monday, date);

        List<Map<String, Object>> teamRows = new ArrayList<Map<String, Object>>();
        int totalShifts = 0;
        for (Team team : TeamDao.all()) {
            if (!"all".equals(selectedTeam) && !team.key.equals(selectedTeam)) {
                continue;
            }
            List<Shift> shifts = ShiftDao.list(team.key, monday.toString(), sunday.toString());
            for (Shift shift : shifts) {
                if (shift.assigneeId != null) {
                    User assignee = UserDao.byId(shift.assigneeId);
                    shift.assigneeName = assignee == null ? null : assignee.name;
                }
            }
            List<WeekLayout.Day> days = WeekLayout.build(monday, shifts, me, displayZone);
            WeekLayout.Day day = days.get(dayIndex);
            int lanes = 1;
            for (WeekLayout.Bar bar : day.getBars()) {
                lanes = Math.max(lanes, bar.getLanes());
            }
            int trackHeight = lanes * 38 + 8;
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("team", team);
            row.put("zone", team.zone);
            row.put("bars", day.getBars());
            row.put("lanes", lanes);
            row.put("trackHeight", trackHeight);
            row.put("count", day.getBars().size());
            teamRows.add(row);
            totalShifts += day.getBars().size();
        }

        DateTimeFormatter weekday = DateTimeFormatter.ofPattern("EEE", Locale.GERMAN);
        DateTimeFormatter dayNumber = DateTimeFormatter.ofPattern("dd.MM.");
        List<Map<String, Object>> weekDays = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = monday.plusDays(i);
            Map<String, Object> entry = new LinkedHashMap<String, Object>();
            entry.put("date", d.toString());
            entry.put("weekday", weekday.format(d));
            entry.put("dayNumber", dayNumber.format(d));
            entry.put("selected", d.equals(date));
            entry.put("today", d.equals(today));
            weekDays.add(entry);
        }

        String dateLabel = DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", Locale.GERMAN).format(date);
        boolean showNow = displayZone != null && date.equals(today);
        double nowPercent = AppClock.nowIn(nowZone).toLocalTime().toSecondOfDay() * 100.0 / 86400.0;

        req.setAttribute("teamRows", teamRows);
        req.setAttribute("weekDays", weekDays);
        req.setAttribute("date", date.toString());
        req.setAttribute("dateLabel", dateLabel);
        req.setAttribute("prevDate", date.minusDays(1).toString());
        req.setAttribute("nextDate", date.plusDays(1).toString());
        req.setAttribute("today", today.toString());
        req.setAttribute("showNow", showNow);
        req.setAttribute("nowPercent", nowPercent);
        req.setAttribute("totalShifts", totalShifts);
        req.setAttribute("selectedTeam", selectedTeam);
        req.setAttribute("zoneMode", zoneMode);
        req.setAttribute("displayZone", displayZone == null ? "Team-Zeit" : displayZone.getId());
        req.setAttribute("teams", TeamDao.all());
        req.setAttribute("users", UserDao.all());
        req.setAttribute("dialogTeams", TeamDao.all());
        req.setAttribute("dialogDate", date.toString());
        req.setAttribute("dialogTeam", "all".equals(selectedTeam) ? me.teamKey : selectedTeam);
        req.setAttribute("canCreate", Role.canCreate(me));
        req.setAttribute("me", me);
        req.getRequestDispatcher("/WEB-INF/views/day.jsp").forward(req, resp);
    }

    private void week(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        User me = SessionAuth.currentUser(req);
        String selected = emptyToNull(req.getParameter("team"));
        if (selected == null || (!"all".equals(selected) && !AppConfig.isKnownTeam(selected))) {
            selected = "all";
        }

        String zoneMode = emptyToNull(req.getParameter("zone"));
        if (zoneMode == null) {
            zoneMode = "Europe/Zurich";
        }
        ZoneId displayZone = null;
        if (!"team".equals(zoneMode)) {
            try {
                displayZone = ZoneId.of(zoneMode);
            } catch (RuntimeException e) {
                zoneMode = "Europe/Zurich";
                displayZone = ZoneId.of(zoneMode);
            }
        }

        LocalDate baseDate = displayZone == null
                ? AppClock.nowInTeam(me.teamKey).toLocalDate()
                : AppClock.nowIn(displayZone).toLocalDate();
        LocalDate monday;
        String week = emptyToNull(req.getParameter("week"));
        try {
            monday = (week == null ? baseDate : LocalDate.parse(week)).with(DayOfWeek.MONDAY);
        } catch (DateTimeParseException e) {
            monday = baseDate.with(DayOfWeek.MONDAY);
        }
        String today = displayZone == null
                ? AppClock.nowInTeam("all".equals(selected) ? me.teamKey : selected).toLocalDate().toString()
                : AppClock.nowIn(displayZone).toLocalDate().toString();

        List<List<WeekLayout.Bar>> perDay = new ArrayList<List<WeekLayout.Bar>>();
        for (int i = 0; i < 7; i++) {
            perDay.add(new ArrayList<WeekLayout.Bar>());
        }
        List<Shift> copySource = null;
        String copyTeamName = null;
        for (Team team : TeamDao.all()) {
            if (!"all".equals(selected) && !team.key.equals(selected)) {
                continue;
            }
            List<Shift> shifts = ShiftDao.list(team.key, monday.toString(), monday.plusDays(6).toString());
            for (Shift shift : shifts) {
                shift.teamName = team.name;
                if (shift.assigneeId != null) {
                    User assignee = UserDao.byId(shift.assigneeId);
                    shift.assigneeName = assignee == null ? null : assignee.name;
                }
            }
            if (team.key.equals(selected)) {
                copySource = shifts;
                copyTeamName = team.name;
            }
            List<WeekLayout.Day> days = WeekLayout.build(monday, shifts, me, displayZone);
            for (int i = 0; i < 7; i++) {
                perDay.get(i).addAll(days.get(i).getBars());
            }
        }

        List<Map<String, Object>> copyPeople = new ArrayList<Map<String, Object>>();
        if (copySource != null) {
            Map<Long, Map<String, Object>> byAssignee = new LinkedHashMap<Long, Map<String, Object>>();
            for (Shift shift : copySource) {
                if (shift.assigneeId == null) {
                    continue;
                }
                Map<String, Object> person = byAssignee.get(shift.assigneeId);
                if (person == null) {
                    person = new LinkedHashMap<String, Object>();
                    person.put("id", shift.assigneeId);
                    person.put("name", shift.assigneeName == null ? "—" : shift.assigneeName);
                    person.put("count", 0);
                    byAssignee.put(shift.assigneeId, person);
                }
                person.put("count", ((Integer) person.get("count")) + 1);
            }
            copyPeople.addAll(byAssignee.values());
            copyPeople.sort((a, b) -> String.valueOf(a.get("name"))
                    .compareToIgnoreCase(String.valueOf(b.get("name"))));
        }

        DateTimeFormatter weekday = DateTimeFormatter.ofPattern("EEE", Locale.GERMAN);
        DateTimeFormatter dayNumber = DateTimeFormatter.ofPattern("dd.MM.");
        List<Map<String, Object>> weekBoard = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = monday.plusDays(i);
            List<WeekLayout.Bar> bars = perDay.get(i);
            bars.sort((a, b) -> {
                int cmp = Integer.compare(a.getStartMinute(), b.getStartMinute());
                if (cmp != 0) {
                    return cmp;
                }
                cmp = a.getPerson().compareTo(b.getPerson());
                return cmp != 0 ? cmp : Long.compare(a.getShift().getId(), b.getShift().getId());
            });
            Map<String, Object> entry = new LinkedHashMap<String, Object>();
            entry.put("date", d.toString());
            entry.put("weekday", weekday.format(d));
            entry.put("dayNumber", dayNumber.format(d));
            entry.put("today", d.toString().equals(today));
            entry.put("bars", bars);
            entry.put("count", bars.size());
            weekBoard.add(entry);
        }

        req.setAttribute("weekBoard", weekBoard);
        req.setAttribute("selectedTeam", selected);
        req.setAttribute("zoneMode", zoneMode);
        req.setAttribute("displayZone", displayZone == null ? "Team-Zeit" : displayZone.getId());
        req.setAttribute("today", today);
        req.setAttribute("week", monday.toString());
        req.setAttribute("prevWeek", monday.minusWeeks(1).toString());
        req.setAttribute("nextWeek", monday.plusWeeks(1).toString());
        req.setAttribute("teams", TeamDao.all());
        req.setAttribute("users", UserDao.all());
        req.setAttribute("dialogTeams", TeamDao.all());
        req.setAttribute("dialogDate", monday.toString());
        req.setAttribute("dialogTeam", "all".equals(selected) ? me.teamKey : selected);
        req.setAttribute("canCreate", Role.canCreate(me));
        req.setAttribute("canCopyWeek", copySource != null && !copyPeople.isEmpty()
                && Role.canCopyWeek(me, selected));
        req.setAttribute("copyPeople", copyPeople);
        req.setAttribute("copyTeamName", copyTeamName);
        req.setAttribute("copySourceLabel", monday.format(dayNumber) + "–"
                + monday.plusDays(6).format(dayNumber));
        req.setAttribute("copyTargetLabel", monday.plusWeeks(1).format(dayNumber) + "–"
                + monday.plusWeeks(1).plusDays(6).format(dayNumber));
        req.setAttribute("me", me);
        req.getRequestDispatcher("/WEB-INF/views/week.jsp").forward(req, resp);
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp, Shift shift)
            throws SQLException, ServletException, IOException {
        User me = SessionAuth.currentUser(req);
        if (shift.assigneeId != null) {
            User assignee = UserDao.byId(shift.assigneeId);
            shift.assigneeName = assignee == null ? null : assignee.name;
        }
        shift.editable = Role.canEdit(me, shift);
        req.setAttribute("shift", shift);
        req.setAttribute("me", me);
        req.getRequestDispatcher("/WEB-INF/views/shift-detail.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Shift shift, String mode)
            throws SQLException, ServletException, IOException {
        User me = SessionAuth.currentUser(req);
        Map<String, Object> form = new LinkedHashMap<String, Object>();
        String start = shift == null ? "" : shift.start;
        String end = shift == null ? "" : shift.end;
        if (shift == null) {
            form.put("team", me.teamKey);
            form.put("assignee", me.id);
        } else {
            form.put("team", shift.teamKey);
            form.put("assignee", shift.assigneeId);
        }
        form.put("start", start);
        form.put("end", end);
        form.put("startDate", TimeUtil.datePart(start));
        form.put("startTime", TimeUtil.timePart(start));
        form.put("endDate", TimeUtil.datePart(end));
        form.put("endTime", TimeUtil.timePart(end));
        req.setAttribute("form", form);
        req.setAttribute("shift", shift);
        req.setAttribute("mode", mode);
        req.setAttribute("teams", TeamDao.all());
        req.setAttribute("users", UserDao.all());
        req.getRequestDispatcher("/WEB-INF/views/shift-form.jsp").forward(req, resp);
    }

    private void saveNew(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        Map<String, Object> form = readForm(req);
        String error = validate(form);
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("form", form);
            req.setAttribute("mode", "new");
            req.setAttribute("teams", TeamDao.all());
            req.setAttribute("users", UserDao.all());
            req.getRequestDispatcher("/WEB-INF/views/shift-form.jsp").forward(req, resp);
            return;
        }
        Team team = TeamDao.byKey(String.valueOf(form.get("team")));
        long id = ShiftFormWriter.create(team.id, (Long) form.get("assignee"),
                String.valueOf(form.get("start")), String.valueOf(form.get("end")));
        resp.sendRedirect(req.getContextPath() + "/shifts/" + id);
    }

    private void saveEdit(HttpServletRequest req, HttpServletResponse resp, String idPart)
            throws SQLException, ServletException, IOException {
        Shift existing = load(idPart);
        if (existing == null) {
            resp.sendError(404);
            return;
        }
        Map<String, Object> form = readForm(req);
        String error = validate(form);
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("form", form);
            req.setAttribute("shift", existing);
            req.setAttribute("mode", "edit");
            req.setAttribute("teams", TeamDao.all());
            req.setAttribute("users", UserDao.all());
            req.getRequestDispatcher("/WEB-INF/views/shift-form.jsp").forward(req, resp);
            return;
        }
        Team team = TeamDao.byKey(String.valueOf(form.get("team")));
        ShiftDao.updateAllFields(existing.id, team.id, (Long) form.get("assignee"),
                String.valueOf(form.get("start")), String.valueOf(form.get("end")));
        resp.sendRedirect(req.getContextPath() + "/shifts/" + existing.id);
    }

    private void copyWeek(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        String team = req.getParameter("team");
        String fromWeek = req.getParameter("from_week");
        if (team == null || !AppConfig.isKnownTeam(team) || fromWeek == null) {
            resp.sendError(422);
            return;
        }
        Set<Long> assignees = null;
        if ("1".equals(req.getParameter("selection"))) {
            assignees = new HashSet<Long>();
            String[] values = req.getParameterValues("assignee");
            if (values != null) {
                for (String value : values) {
                    try {
                        assignees.add(Long.parseLong(value));
                    } catch (NumberFormatException ignored) {
                        // Ignore malformed selections; the set stays valid.
                    }
                }
            }
            if (assignees.isEmpty()) {
                resp.sendError(422);
                return;
            }
        }
        LocalDate target;
        try {
            LocalDate date = LocalDate.parse(fromWeek);
            ShiftDao.copyWeek(team, date, assignees);
            target = date.with(DayOfWeek.MONDAY).plusWeeks(1);
        } catch (DateTimeParseException e) {
            resp.sendError(422);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/shifts?team=" + team + "&week=" + target);
    }

    private Map<String, Object> readForm(HttpServletRequest req) {
        Map<String, Object> form = new LinkedHashMap<String, Object>();
        String team = req.getParameter("team");
        String assignee = req.getParameter("assignee");
        String start = req.getParameter("start");
        String end = req.getParameter("end");
        if (start == null || start.trim().isEmpty()) {
            start = TimeUtil.combine(req.getParameter("start_date"), req.getParameter("start_time"));
        }
        if (end == null || end.trim().isEmpty()) {
            end = TimeUtil.combine(req.getParameter("end_date"), req.getParameter("end_time"));
        }
        form.put("team", team == null ? "" : team.trim());
        Long assigneeId = null;
        try {
            assigneeId = assignee == null ? null : Long.parseLong(assignee.trim());
        } catch (NumberFormatException ignored) {
            // null is reported by validation
        }
        form.put("assignee", assigneeId);
        form.put("start", start == null ? "" : start.trim());
        form.put("end", end == null ? "" : end.trim());
        form.put("startDate", TimeUtil.datePart(form.get("start").toString()));
        form.put("startTime", TimeUtil.timePart(form.get("start").toString()));
        form.put("endDate", TimeUtil.datePart(form.get("end").toString()));
        form.put("endTime", TimeUtil.timePart(form.get("end").toString()));
        return form;
    }

    private String validate(Map<String, Object> form) {
        String team = String.valueOf(form.get("team"));
        if (!AppConfig.isKnownTeam(team)) {
            return "Unbekanntes Team.";
        }
        if (form.get("assignee") == null) {
            return "Die Person fehlt.";
        }
        String start = String.valueOf(form.get("start"));
        String end = String.valueOf(form.get("end"));
        try {
            TimeUtil.parseLocal(start);
            TimeUtil.parseLocal(end);
            if (!TimeUtil.endAfterStart(start, end)) {
                return "Ende liegt vor dem Start.";
            }
        } catch (RuntimeException e) {
            return "Datum oder Zeit ist ungültig.";
        }
        return null;
    }

    private Shift load(String idPart) throws SQLException {
        try {
            return ShiftDao.byId(Long.parseLong(idPart));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
