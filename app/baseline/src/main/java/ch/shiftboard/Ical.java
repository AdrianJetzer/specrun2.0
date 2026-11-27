package ch.shiftboard;

public final class Ical {
    private Ical() {
    }

    public static String render(Shift shift) {
        String zone = AppConfig.zoneForTeam(shift.teamKey);
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\r\n");
        sb.append("VERSION:2.0\r\n");
        sb.append("PRODID:-//Shiftboard//DE\r\n");
        sb.append("BEGIN:VEVENT\r\n");
        sb.append("UID:shift-").append(shift.id).append("@shiftboard.test\r\n");
        sb.append("DTSTAMP:").append(TimeUtil.formatUtc(AppClock.now())).append("\r\n");
        sb.append("DTSTART;TZID=").append(zone).append(":")
                .append(TimeUtil.formatForCalendar(shift.start)).append("\r\n");
        sb.append("DTEND;TZID=").append(zone).append(":")
                .append(TimeUtil.formatForCalendar(shift.end)).append("\r\n");
        sb.append("SUMMARY:").append(shift.kind).append(" ").append(shift.teamKey).append("\r\n");
        sb.append("END:VEVENT\r\n");
        sb.append("END:VCALENDAR\r\n");
        return sb.toString();
    }
}
