package ch.shiftboard;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Environment-driven configuration. The operations contract fixes the names.
 */
public final class AppConfig {
    private static final Logger LOG = Logger.getLogger(AppConfig.class.getName());

    private static final Map<String, String> TEAM_ZONES = new HashMap<String, String>();
    static {
        TEAM_ZONES.put("zurich", "Europe/Zurich");
        TEAM_ZONES.put("singapore", "Asia/Singapore");
        TEAM_ZONES.put("denver", "America/Denver");
    }

    private AppConfig() {
    }

    public static int port() {
        String raw = System.getenv("SHIFTBOARD_PORT");
        if (raw == null || raw.trim().isEmpty()) {
            return 8080;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            LOG.warning("SHIFTBOARD_PORT is not a number: " + raw + "; using 8080");
            return 8080;
        }
    }

    public static String dbPath() {
        String raw = System.getenv("SHIFTBOARD_DB");
        if (raw == null || raw.trim().isEmpty()) {
            return "data/shiftboard";
        }
        return raw.trim();
    }

    public static Instant fixedNow() {
        String raw = System.getenv("SHIFTBOARD_NOW");
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ignored) {
            try {
                return OffsetDateTime.parse(value).toInstant();
            } catch (DateTimeParseException e) {
                LOG.warning("SHIFTBOARD_NOW is not an ISO instant: " + value + "; using system time");
                return null;
            }
        }
    }

    public static String zoneForTeam(String teamKey) {
        String zone = TEAM_ZONES.get(teamKey);
        return zone == null ? "UTC" : zone;
    }

    public static ZoneId zoneIdForTeam(String teamKey) {
        return ZoneId.of(zoneForTeam(teamKey));
    }

    public static boolean isKnownTeam(String teamKey) {
        return teamKey != null && TEAM_ZONES.containsKey(teamKey);
    }
}
