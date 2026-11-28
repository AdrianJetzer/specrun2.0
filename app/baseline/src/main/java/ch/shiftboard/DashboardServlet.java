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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if (!SessionAuth.requirePageLogin(req, resp)) {
                return;
            }
            List<Map<String, Object>> teams = new ArrayList<Map<String, Object>>();
            for (Team team : TeamDao.all()) {
                String now = AppClock.nowTeamString(team.key);
                List<Shift> onDuty = new ArrayList<Shift>();
                for (Shift shift : ShiftDao.list(team.key, null, null)) {
                    if (shift.start.compareTo(now) <= 0 && shift.end.compareTo(now) > 0) {
                        if (shift.assigneeId != null) {
                            User assignee = UserDao.byId(shift.assigneeId);
                            shift.assigneeName = assignee == null ? null : assignee.name;
                        }
                        onDuty.add(shift);
                    }
                }
                Map<String, Object> entry = new LinkedHashMap<String, Object>();
                entry.put("team", team);
                entry.put("now", now);
                entry.put("onDuty", onDuty);
                teams.add(entry);
            }
            User me = SessionAuth.currentUser(req);
            ZoneId weekZone = AppConfig.zoneIdForTeam(me.teamKey);
            LocalDate weekToday = AppClock.nowIn(weekZone).toLocalDate();
            LocalDate monday = weekToday.with(DayOfWeek.MONDAY);
            DateTimeFormatter weekday = DateTimeFormatter.ofPattern("EEE", Locale.GERMAN);
            DateTimeFormatter dayNumber = DateTimeFormatter.ofPattern("dd.MM.");

            List<Map<String, Object>> weekDays = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < 7; i++) {
                LocalDate d = monday.plusDays(i);
                Map<String, Object> entry = new LinkedHashMap<String, Object>();
                entry.put("date", d.toString());
                entry.put("weekday", weekday.format(d));
                entry.put("dayNumber", dayNumber.format(d));
                entry.put("today", d.equals(weekToday));
                weekDays.add(entry);
            }

            List<Map<String, Object>> weekRows = new ArrayList<Map<String, Object>>();
            for (Team team : TeamDao.all()) {
                List<Shift> shifts = ShiftDao.list(team.key, monday.toString(),
                        monday.plusDays(6).toString());
                for (Shift shift : shifts) {
                    if (shift.assigneeId != null) {
                        User assignee = UserDao.byId(shift.assigneeId);
                        shift.assigneeName = assignee == null ? null : assignee.name;
                    }
                }
                List<List<WeekLayout.Bar>> cells = new ArrayList<List<WeekLayout.Bar>>();
                for (WeekLayout.Day day : WeekLayout.build(monday, shifts, me, weekZone)) {
                    cells.add(day.getBars());
                }
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("team", team);
                row.put("cells", cells);
                weekRows.add(row);
            }

            req.setAttribute("teams", teams);
            req.setAttribute("weekRows", weekRows);
            req.setAttribute("weekDays", weekDays);
            req.setAttribute("weekZone", weekZone.getId());
            req.setAttribute("dialogDate", monday.toString());
            req.setAttribute("dialogTeam", me.teamKey);
            req.setAttribute("dialogTeams", TeamDao.all());
            req.setAttribute("users", UserDao.all());
            req.setAttribute("canCreate", Role.canCreate(me));
            req.setAttribute("me", me);
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
