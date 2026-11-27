package ch.shiftboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class TeamDao {
    private TeamDao() {
    }

    public static List<Team> all() throws SQLException {
        List<Team> result = new ArrayList<Team>();
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "SELECT id, key, name, zone FROM teams ORDER BY id")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(row(rs));
                }
            }
        }
        return result;
    }

    public static Team byKey(String key) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "SELECT id, key, name, zone FROM teams WHERE key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    public static Team byId(long id) throws SQLException {
        try (PreparedStatement ps = Db.connection().prepareStatement(
                "SELECT id, key, name, zone FROM teams WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? row(rs) : null;
            }
        }
    }

    private static Team row(ResultSet rs) throws SQLException {
        return new Team(rs.getLong("id"), rs.getString("key"), rs.getString("name"), rs.getString("zone"));
    }
}
