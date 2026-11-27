package ch.shiftboard;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * One shared time helper. Display, the calendar export and copy-week all use
 * the same local-text parsing and formatting. That is convenient now and the
 * reason a later change is dangerous.
 */
public final class TimeUtil {
    private static final DateTimeFormatter LOCAL =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter ICAL =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private static final DateTimeFormatter ICAL_UTC =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private TimeUtil() {
    }

    public static LocalDateTime parseLocal(String text) {
        return LocalDateTime.parse(text, LOCAL);
    }

    /** Deliberately lenient: the old import formats and dirty data rely on it. */
    public static java.util.Date parseLenient(String text) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        format.setLenient(true);
        try {
            return format.parse(text);
        } catch (ParseException e) {
            return null;
        }
    }

    public static String formatLocal(LocalDateTime value) {
        return LOCAL.format(value);
    }

    public static String formatForDisplay(String text) {
        return formatLocal(parseLocal(text));
    }

    public static String addDays(String text, int days) {
        return formatLocal(parseLocal(text).plusDays(days));
    }

    /**
     * The calendar export goes through the same display formatter first. A
     * change to the display path therefore also changes the export.
     */
    public static String formatForCalendar(String text) {
        String display = formatForDisplay(text);
        String date = display.substring(0, 10).replace("-", "");
        String time = display.substring(11).replace(":", "");
        return date + "T" + time + "00";
    }

    public static String formatUtc(Instant instant) {
        return ICAL_UTC.format(instant);
    }

    public static String nextDay(String day) {
        return LocalDate.parse(day).plusDays(1).toString();
    }

    public static boolean endAfterStart(String start, String end) {
        return parseLocal(end).isAfter(parseLocal(start));
    }

    public static String datePart(String local) {
        return local == null || local.length() < 10 ? "" : local.substring(0, 10);
    }

    public static String timePart(String local) {
        return local == null || local.length() < 16 ? "" : local.substring(11, 16);
    }

    public static String timeLabel(LocalDateTime value) {
        return String.format("%02d:%02d", value.getHour(), value.getMinute());
    }

    public static String combine(String date, String time) {
        String d = date == null ? "" : date.trim();
        String t = time == null ? "" : time.trim();
        if (t.length() >= 5) {
            t = t.substring(0, 5);
        }
        if (d.isEmpty() || t.isEmpty()) {
            return "";
        }
        return d + " " + t;
    }

    public static java.util.Date toDate(LocalDateTime value) {
        return Date.from(value.toInstant(ZoneOffset.UTC));
    }
}
