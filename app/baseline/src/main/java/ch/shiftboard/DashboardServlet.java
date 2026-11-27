package ch.shiftboard;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
            req.setAttribute("teams", teams);
            req.setAttribute("me", SessionAuth.currentUser(req));
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
