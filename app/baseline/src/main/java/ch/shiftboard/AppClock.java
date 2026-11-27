package ch.shiftboard;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * The app clock. When SHIFTBOARD_NOW is set, the clock stands still.
 */
public final class AppClock {
    private static final DateTimeFormatter TEAM_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private AppClock() {
    }

    public static Instant now() {
        Instant fixed = AppConfig.fixedNow();
        return fixed != null ? fixed : Instant.now();
    }

    public static Date nowDate() {
        return Date.from(now());
    }

    public static LocalDateTime nowIn(ZoneId zone) {
        return LocalDateTime.ofInstant(now(), zone);
    }

    public static LocalDateTime nowInTeam(String teamKey) {
        return nowIn(AppConfig.zoneIdForTeam(teamKey));
    }

    public static String nowTeamString(String teamKey) {
        return TEAM_FORMAT.format(nowInTeam(teamKey));
    }
}
