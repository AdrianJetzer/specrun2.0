package ch.shiftboard;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public final class SessionAuth {
    public static final String USER_ID = "userId";

    private SessionAuth() {
    }

    public static void login(HttpServletRequest req, User user) {
        HttpSession session = req.getSession(true);
        session.setAttribute(USER_ID, user.id);
        CurrentUserHolder.set(user);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        CurrentUserHolder.clear();
    }

    public static Long userId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(USER_ID);
        return value instanceof Long ? (Long) value : null;
    }

    public static User currentUser(HttpServletRequest req) throws java.sql.SQLException {
        Long id = userId(req);
        return id == null ? null : UserDao.byId(id);
    }

    public static boolean requireApiLogin(HttpServletRequest req, HttpServletResponse resp)
            throws java.sql.SQLException, IOException {
        if (currentUser(req) == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "not_logged_in", "Nicht angemeldet.");
            return false;
        }
        return true;
    }

    public static boolean requirePageLogin(HttpServletRequest req, HttpServletResponse resp)
            throws java.sql.SQLException, IOException {
        if (currentUser(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    /**
     * Returns a user derived from the request.
     */
    public static User userFromRequest(HttpServletRequest req) throws java.sql.SQLException {
        String parameter = req.getParameter("user");
        if (parameter != null && !parameter.trim().isEmpty()) {
            try {
                User user = UserDao.byId(Long.parseLong(parameter.trim()));
                if (user != null) {
                    return user;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the static holder
            }
        }
        User holder = CurrentUserHolder.get();
        return holder != null ? holder : currentUser(req);
    }
}
