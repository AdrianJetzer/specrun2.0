package ch.shiftboard;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class UsersPageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if (!SessionAuth.requirePageLogin(req, resp)) {
                return;
            }
            User me = SessionAuth.currentUser(req);
            java.util.List<User> users = UserDao.all();
            int activeAdmins = 0;
            for (User user : users) {
                if (user.isAdmin() && user.active) {
                    activeAdmins++;
                }
            }
            boolean canDeactivate = Role.canDeactivate(me);
            req.setAttribute("users", users);
            req.setAttribute("canDeactivate", canDeactivate);
            req.setAttribute("canActivate", canDeactivate || activeAdmins == 0);
            req.setAttribute("activeAdmins", activeAdmins);
            req.setAttribute("me", me);
            req.getRequestDispatcher("/WEB-INF/views/users.jsp").forward(req, resp);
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
            if (path != null && path.endsWith("/deactivate")) {
                String idPart = path.substring(1, path.length() - "/deactivate".length());
                ShiftDao.deactivate(Long.parseLong(idPart));
                resp.sendRedirect(req.getContextPath() + "/users");
                return;
            }
            if (path != null && path.endsWith("/activate")) {
                String idPart = path.substring(1, path.length() - "/activate".length());
                UserDao.setActive(Long.parseLong(idPart), true);
                resp.sendRedirect(req.getContextPath() + "/users");
                return;
            }
            resp.sendError(404);
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (NumberFormatException e) {
            resp.sendError(404);
        }
    }
}
