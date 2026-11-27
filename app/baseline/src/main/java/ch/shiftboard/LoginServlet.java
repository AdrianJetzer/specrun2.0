package ch.shiftboard;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if ("/logout".equals(req.getServletPath())) {
                SessionAuth.logout(req);
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            if (SessionAuth.currentUser(req) != null) {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            User user = email == null ? null : UserDao.byEmail(email);
            if (user == null || !user.active || password == null
                    || !Passwords.matches(password, user.passwordHash)) {
                req.setAttribute("error", "E-Mail oder Passwort ist falsch.");
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            SessionAuth.login(req, user);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
