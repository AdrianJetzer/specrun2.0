package ch.shiftboard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Read-only layout for the week view. Shifts are split at midnight, positioned
 * by minute of day and put into lanes so overlapping shifts are visible next to
 * each other. Nothing here changes stored data.
 */
public final class WeekLayout {
    private static final DateTimeFormatter DAY_LABEL =
            DateTimeFormatter.ofPattern("EEE dd.MM.", Locale.GERMAN);

    private WeekLayout() {
    }

    public static List<Day> build(LocalDate monday, List<Shift> shifts, User user) {
        return build(monday, shifts, user, null);
    }

    /**
     * When displayZone is null, each shift keeps its team-local text. When it
     * is set, every shift is converted to that zone first; that is what makes
     * cross-team overlaps visible on one axis.
     */
    public static List<Day> build(LocalDate monday, List<Shift> shifts, User user, ZoneId displayZone) {
        List<Day> days = new ArrayList<Day>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
            List<Bar> bars = new ArrayList<Bar>();
            for (Shift shift : shifts) {
                LocalDateTime start;
                LocalDateTime end;
                try {
                    start = TimeUtil.parseLocal(shift.start);
                    end = TimeUtil.parseLocal(shift.end);
                    if (displayZone != null) {
                        ZoneId teamZone = ZoneId.of(AppConfig.zoneForTeam(shift.teamKey));
                        start = ZonedDateTime.of(start, teamZone).withZoneSameInstant(displayZone)
                                .toLocalDateTime();
                        end = ZonedDateTime.of(end, teamZone).withZoneSameInstant(displayZone)
                                .toLocalDateTime();
                    }
                } catch (RuntimeException e) {
                    continue;
                }
                LocalDateTime segmentStart = start.isAfter(dayStart) ? start : dayStart;
                LocalDateTime segmentEnd = end.isBefore(dayEnd) ? end : dayEnd;
                if (!segmentStart.isBefore(segmentEnd)) {
                    continue;
                }
                Bar bar = new Bar();
                bar.shift = shift;
                bar.timeLabel = TimeUtil.timeLabel(start) + "–" + TimeUtil.timeLabel(end);
                bar.startMinute = minuteOfDay(segmentStart.toLocalTime(), false);
                bar.endMinute = minuteOfDay(segmentEnd.toLocalTime(), segmentEnd.equals(dayEnd));
                if (bar.endMinute <= bar.startMinute) {
                    continue;
                }
                bar.top = bar.startMinute * 100.0 / 1440.0;
                bar.height = (bar.endMinute - bar.startMinute) * 100.0 / 1440.0;
                bar.editable = Role.canEdit(user, shift);
                bar.fullSegment = segmentStart.equals(start) && segmentEnd.equals(end);
                long fullStart = ChronoUnit.MINUTES.between(dayStart, start);
                long fullEnd = ChronoUnit.MINUTES.between(dayStart, end);
                bar.fullStartMinute = (int) fullStart;
                bar.fullEndMinute = (int) fullEnd;
                bar.movable = bar.editable && shift.assigneeId != null
                        && fullStart < 1440 && fullEnd > 0;
                bar.resizeStart = bar.movable && fullStart >= 0;
                bar.resizeEnd = bar.movable && fullEnd <= 1440;
                bars.add(bar);
            }
            assignLanes(bars);
            Day day = new Day();
            day.date = date;
            day.label = DAY_LABEL.format(date);
            day.bars = bars;
            days.add(day);
        }
        return days;
    }

    private static int minuteOfDay(LocalTime time, boolean midnightAsEnd) {
        int minutes = time.getHour() * 60 + time.getMinute();
        if (minutes == 0 && midnightAsEnd) {
            return 1440;
        }
        return minutes;
    }

    private static void assignLanes(List<Bar> bars) {
        Collections.sort(bars, new Comparator<Bar>() {
            @Override
            public int compare(Bar a, Bar b) {
                int byStart = Integer.compare(a.startMinute, b.startMinute);
                if (byStart != 0) {
                    return byStart;
                }
                int byEnd = Integer.compare(a.endMinute, b.endMinute);
                return byEnd != 0 ? byEnd : Long.compare(a.shift.id, b.shift.id);
            }
        });
        List<Integer> laneEnds = new ArrayList<Integer>();
        for (Bar bar : bars) {
            int lane = -1;
            for (int i = 0; i < laneEnds.size(); i++) {
                if (laneEnds.get(i) <= bar.startMinute) {
                    lane = i;
                    break;
                }
            }
            if (lane < 0) {
                lane = laneEnds.size();
                laneEnds.add(bar.endMinute);
            } else {
                laneEnds.set(lane, bar.endMinute);
            }
            bar.lane = lane;
        }
        int lanes = Math.max(1, laneEnds.size());
        for (Bar bar : bars) {
            bar.lanes = lanes;
            bar.left = bar.lane * 100.0 / lanes;
            bar.width = 100.0 / lanes;
        }
    }

    public static class Day {
        public LocalDate date;
        public String label;
        public List<Bar> bars;

        public LocalDate getDate() {
            return date;
        }

        public String getDateString() {
            return date.toString();
        }

        public String getLabel() {
            return label;
        }

        public List<Bar> getBars() {
            return bars;
        }
    }

    public static class Bar {
        public Shift shift;
        public int startMinute;
        public int endMinute;
        public double top;
        public double height;
        public double left;
        public double width;
        public int lane;
        public int lanes;
        public boolean editable;
        public boolean fullSegment;
        public int fullStartMinute;
        public int fullEndMinute;
        public boolean movable;
        public boolean resizeStart;
        public boolean resizeEnd;
        public String timeLabel;

        public Shift getShift() {
            return shift;
        }

        public String getPerson() {
            return shift.assigneeName == null || shift.assigneeName.isEmpty() ? "—" : shift.assigneeName;
        }

        public String getTimeLabel() {
            return timeLabel;
        }

        public String getSegmentLabel() {
            return String.format("%02d:%02d–%02d:%02d",
                    startMinute / 60, startMinute % 60, endMinute / 60, endMinute % 60);
        }

        public double getTop() {
            return top;
        }

        public double getHeight() {
            return height;
        }

        public double getLeft() {
            return left;
        }

        public double getWidth() {
            return width;
        }

        public int getLane() {
            return lane;
        }

        public int getLanes() {
            return lanes;
        }

        public int getStartMinute() {
            return startMinute;
        }

        public int getEndMinute() {
            return endMinute;
        }

        public boolean isEditable() {
            return editable;
        }

        public boolean isFullSegment() {
            return fullSegment;
        }

        public int getFullStartMinute() {
            return fullStartMinute;
        }

        public int getFullEndMinute() {
            return fullEndMinute;
        }

        public boolean isMovable() {
            return movable;
        }

        public boolean isResizeStart() {
            return resizeStart;
        }

        public boolean isResizeEnd() {
            return resizeEnd;
        }
    }
}
