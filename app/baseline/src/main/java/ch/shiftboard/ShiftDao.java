package ch.shiftboard;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ShiftDao {
    private static final String SELECT =
            "SELECT s.id, s.team_id, t.key AS team_key, t.name AS team_name, s.assignee_id, "
                    + "s.start_local, s.end_local, s.status "
                    + "FROM shifts s JOIN teams t ON t.id = s.team_id ";

    private ShiftDao() {
    }

    public static List<Shift> list(String teamKey, String from, String to) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1");
        List<Object> params = new ArrayList<Object>();
        if (teamKey != null && !teamKey.isEmpty()) {
            sql.append(" AND t.key = ?");
            params.add(teamKey);
        }
        if (from != null && !from.isEmpty()) {
            sql.append(" AND s.start_local >= ?");
            params.add(from + " 00:00");
        }
        if (to != null && !to.isEmpty()) {
            sql.append(" AND s.start_local < ?");
            params.add(TimeUtil.nextDay(to) + " 00:00");
        }
        // Ordered by start only; equal start times have no promised order.
        sql.append(" ORDER BY s.start_local");
        try (PreparedStatement ps = Db.connection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<Shift> result = new ArrayList<Shift>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(row(rs));
                }
            }
            return result;
        }
    }

    public static Shift byId(long id) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(SELECT + "WHERE s.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    public static Shift create(long teamId, Long assigneeId, String start, String end)
            throws SQLException {
        String sql = "INSERT INTO shifts(team_id, assignee_id, start_local, end_local, status) "
                + "VALUES(?,?,?,?, 'planned')";
        try (PreparedStatement ps = Db.connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, teamId);
            if (assigneeId == null) {
                ps.setObject(2, null);
            } else {
                ps.setLong(2, assigneeId);
            }
            ps.setString(3, start);
            ps.setString(4, end);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return byId(keys.getLong(1));
                }
            }
        }
        throw new SQLException("No generated shift id");
    }

    public static Shift updateAllFields(long id, long teamId, Long assigneeId,
                                        String start, String end) throws SQLException {
        String sql = "UPDATE shifts SET team_id = ?, assignee_id = ?, start_local = ?, end_local = ? "
                + "WHERE id = ?";
        try (PreparedStatement ps = Db.connection().prepareStatement(sql)) {
            ps.setLong(1, teamId);
            if (assigneeId == null) {
                ps.setObject(2, null);
            } else {
                ps.setLong(2, assigneeId);
            }
            ps.setString(3, start);
            ps.setString(4, end);
            ps.setLong(5, id);
            ps.executeUpdate();
        }
        return byId(id);
    }

    public static Shift confirm(long id) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "UPDATE shifts SET status = 'confirmed' WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
        return byId(id);
    }

    public static int copyWeek(String teamKey, LocalDate weekStart) throws SQLException {
        return copyWeek(teamKey, weekStart, null);
    }

    public static int copyWeek(String teamKey, LocalDate weekStart, Set<Long> assignees)
            throws SQLException {
        LocalDate monday = weekStart.with(DayOfWeek.MONDAY);
        String from = monday.toString();
        String to = monday.plusDays(6).toString();
        List<Shift> source = list(teamKey, from, to);
        int copied = 0;
        String insert = "INSERT INTO shifts(team_id, assignee_id, start_local, end_local, status) "
                + "VALUES(?,?,?,?,?)";
        for (Shift shift : source) {
            if (assignees != null
                    && (shift.assigneeId == null || !assignees.contains(shift.assigneeId))) {
                continue;
            }
            String newStart = TimeUtil.addDays(shift.start, 7);
            String newEnd = TimeUtil.addDays(shift.end, 7);
            try (PreparedStatement ps = Db.connection().prepareStatement(insert)) {
                ps.setLong(1, shift.teamId);
                if (shift.assigneeId == null) {
                    ps.setObject(2, null);
                } else {
                    ps.setLong(2, shift.assigneeId);
                }
                ps.setString(3, newStart);
                ps.setString(4, newEnd);
                ps.setString(5, shift.status);
                ps.executeUpdate();
            }
            copied++;
        }
        return copied;
    }

    public static int countUpcoming(long userId) throws SQLException {
        User user = UserDao.byId(userId);
        if (user == null) {
            return 0;
        }
        String now = AppClock.nowTeamString(user.teamKey);
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "SELECT COUNT(*) FROM shifts WHERE assignee_id = ? AND start_local > ?")) {
            ps.setLong(1, userId);
            ps.setString(2, now);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Deactivates a person and moves their future shifts to the chosen target.
     * -1: unknown user, -2: future shifts but no target, -3: invalid target.
     */
    public static int deactivate(long userId, Long targetId) throws SQLException {
        User user = UserDao.byId(userId);
        if (user == null) {
            return -1;
        }
        int upcoming = countUpcoming(userId);
        if (upcoming > 0) {
            if (targetId == null) {
                return -2;
            }
            User target = UserDao.byId(targetId);
            if (target == null || !target.active || target.id == user.id
                    || !target.teamKey.equals(user.teamKey)) {
                return -3;
            }
        }
        UserDao.setActive(userId, false);
        if (upcoming == 0) {
            return 0;
        }
        String now = AppClock.nowTeamString(user.teamKey);
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "UPDATE shifts SET assignee_id = ? WHERE assignee_id = ? AND start_local > ?")) {
            ps.setLong(1, targetId);
            ps.setLong(2, userId);
            ps.setString(3, now);
            return ps.executeUpdate();
        }
    }

    public static int deactivate(long userId) throws SQLException {
        User user = UserDao.byId(userId);
        if (user == null) {
            return -1;
        }
        UserDao.setActive(userId, false);
        User lead = UserDao.leadOfTeam(user.teamId);
        if (lead == null || lead.id == user.id) {
            return 0;
        }
        String now = AppClock.nowTeamString(user.teamKey);
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "UPDATE shifts SET assignee_id = ? WHERE assignee_id = ? AND start_local > ?")) {
            ps.setLong(1, lead.id);
            ps.setLong(2, userId);
            ps.setString(3, now);
            return ps.executeUpdate();
        }
    }

    private static Shift row(ResultSet rs) throws SQLException {
        Shift shift = new Shift();
        shift.id = rs.getLong("id");
        shift.teamId = rs.getLong("team_id");
        shift.teamKey = rs.getString("team_key");
        shift.teamName = rs.getString("team_name");
        long assignee = rs.getLong("assignee_id");
        shift.assigneeId = rs.wasNull() ? null : assignee;
        shift.start = rs.getString("start_local");
        shift.end = rs.getString("end_local");
        shift.status = rs.getString("status");
        return shift;
    }
}
