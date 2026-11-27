package ch.shiftboard;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The form path of shift creation. It has its own INSERT, its own trimming and
 * its own error handling. Ticket A is about bringing this together with the API
 * and copy-week paths without changing behaviour.
 */
public final class ShiftFormWriter {
    private ShiftFormWriter() {
    }

    public static long create(long teamId, long assigneeId, String kind, String start, String end)
            throws SQLException {
        String sql = "INSERT INTO shifts(team_id, assignee_id, start_local, end_local, kind, status) "
                + "VALUES(?,?,?,?,?, 'planned')";
        try (PreparedStatement ps = Db.connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, teamId);
            ps.setLong(2, assigneeId);
            ps.setString(3, start.trim());
            ps.setString(4, end.trim());
            ps.setString(5, kind.trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated shift id");
    }
}
