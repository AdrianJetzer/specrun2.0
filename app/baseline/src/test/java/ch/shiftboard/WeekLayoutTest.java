package ch.shiftboard;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WeekLayoutTest {
    @Test
    public void putsOverlappingShiftsInTwoLanes() {
        Shift business = shift(1, "Anna", "business", "2026-03-02 08:00", "2026-03-02 17:00");
        Shift primary = shift(2, "Marco", "primary", "2026-03-02 09:00", "2026-03-02 10:00");

        List<WeekLayout.Day> days = WeekLayout.build(
                LocalDate.of(2026, 3, 2), Arrays.asList(business, primary), admin());

        WeekLayout.Day monday = days.get(0);
        assertEquals(2, monday.getBars().size());
        WeekLayout.Bar first = monday.getBars().get(0);
        WeekLayout.Bar second = monday.getBars().get(1);
        assertEquals(2, first.getLanes());
        assertEquals(0.0, first.getLeft(), 0.01);
        assertEquals(50.0, first.getWidth(), 0.01);
        assertEquals(50.0, second.getLeft(), 0.01);
        assertEquals(50.0, second.getWidth(), 0.01);
        assertEquals(33.33, first.getTop(), 0.1);
        assertEquals(37.5, first.getHeight(), 0.1);
    }

    @Test
    public void splitsAShiftAtMidnight() {
        Shift night = shift(3, "Lena", "secondary", "2026-03-02 22:00", "2026-03-03 02:00");

        List<WeekLayout.Day> days = WeekLayout.build(
                LocalDate.of(2026, 3, 2), Arrays.asList(night), admin());

        assertEquals(1, days.get(0).getBars().size());
        assertEquals(1, days.get(1).getBars().size());
        assertEquals(91.66, days.get(0).getBars().get(0).getTop(), 0.1);
        assertEquals(8.33, days.get(0).getBars().get(0).getHeight(), 0.1);
        assertEquals(0.0, days.get(1).getBars().get(0).getTop(), 0.01);
        assertEquals(8.33, days.get(1).getBars().get(0).getHeight(), 0.1);
    }

    @Test
    public void convertsToACommonZone() {
        Shift zurich = shift(5, "Anna", "business", "2026-03-02 08:00", "2026-03-02 17:00");

        List<WeekLayout.Day> days = WeekLayout.build(
                LocalDate.of(2026, 3, 2), Arrays.asList(zurich), admin(), ZoneId.of("UTC"));

        WeekLayout.Bar bar = days.get(0).getBars().get(0);
        assertEquals(29.16, bar.getTop(), 0.1);
        assertEquals(37.5, bar.getHeight(), 0.1);
        assertEquals("07:00–16:00", bar.getTimeLabel());
    }

    @Test
    public void adjustsTimeInTheSpringGap() {
        Shift gap = shift(6, "Lena", "secondary", "2026-03-29 02:30", "2026-03-29 08:00");

        List<WeekLayout.Day> days = WeekLayout.build(
                LocalDate.of(2026, 3, 29), Arrays.asList(gap), admin(), ZoneId.of("UTC"));

        WeekLayout.Bar bar = days.get(0).getBars().get(0);
        assertEquals(6.25, bar.getTop(), 0.1);
        assertEquals(18.75, bar.getHeight(), 0.1);
        assertEquals("01:30–06:00", bar.getTimeLabel());
    }

    @Test
    public void ignoresShiftsOutsideTheWeek() {
        Shift other = shift(4, "Tom", "business", "2026-03-09 08:00", "2026-03-09 17:00");
        List<WeekLayout.Day> days = WeekLayout.build(
                LocalDate.of(2026, 3, 2), Arrays.asList(other), admin());
        for (WeekLayout.Day day : days) {
            assertTrue(day.getBars().isEmpty());
        }
    }

    private static Shift shift(long id, String person, String kind, String start, String end) {
        Shift shift = new Shift();
        shift.id = id;
        shift.teamKey = "zurich";
        shift.assigneeName = person;
        shift.kind = kind;
        shift.start = start;
        shift.end = end;
        return shift;
    }

    private static User admin() {
        User user = new User();
        user.role = "admin";
        user.teamKey = "zurich";
        return user;
    }
}
