package ch.shiftboard;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class UserDao {
    private static final String SELECT =
            "SELECT u.id, u.name, u.email, u.password_hash, u.team_id, u.role, u.active, "
                    + "t.key AS team_key, t.name AS team_name "
                    + "FROM users u JOIN teams t ON t.id = u.team_id ";

    private UserDao() {
    }

    public static User byId(long id) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(SELECT + "WHERE u.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    public static User byEmail(String email) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(SELECT + "WHERE u.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    public static List<User> all() throws SQLException {
        List<User> result = new ArrayList<User>();
        try (PreparedStatement ps = Db.connection().prepareStatement(SELECT + "ORDER BY u.id")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(row(rs));
                }
            }
        }
        return result;
    }

    public static User leadOfTeam(long teamId) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(
                SELECT + "WHERE u.team_id = ? AND u.role = 'lead' AND u.active = TRUE ORDER BY u.id LIMIT 1")) {
            ps.setLong(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    public static void setActive(long id, boolean active) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "UPDATE users SET active = ? WHERE id = ?")) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private static User row(ResultSet rs) throws SQLException {
        User user = new User();
        user.id = rs.getLong("id");
        user.name = rs.getString("name");
        user.email = rs.getString("email");
        user.passwordHash = rs.getString("password_hash");
        user.teamId = rs.getLong("team_id");
        user.teamKey = rs.getString("team_key");
        user.teamName = rs.getString("team_name");
        user.role = rs.getString("role");
        user.active = rs.getBoolean("active");
        return user;
    }
}
