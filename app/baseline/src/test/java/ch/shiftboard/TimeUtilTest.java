package ch.shiftboard;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TimeUtilTest {
    @Test
    public void formatsAndAddsDaysInLocalText() {
        assertEquals("2026-03-02 08:00", TimeUtil.formatForDisplay("2026-03-02 08:00"));
        assertEquals("2026-03-09 08:00", TimeUtil.addDays("2026-03-02 08:00", 7));
        assertEquals("20260302T080000", TimeUtil.formatForCalendar("2026-03-02 08:00"));
        assertEquals("2026-03-02 08:00",
                TimeUtil.combine("2026-03-02", "08:00"));
        assertEquals("2026-03-02", TimeUtil.datePart("2026-03-02 08:00"));
        assertEquals("08:00", TimeUtil.timePart("2026-03-02 08:00"));
    }

    @Test
    public void comparesStartAndEnd() {
        assertTrue(TimeUtil.endAfterStart("2026-03-02 08:00", "2026-03-02 17:00"));
        assertFalse(TimeUtil.endAfterStart("2026-03-02 17:00", "2026-03-02 08:00"));
    }
}
