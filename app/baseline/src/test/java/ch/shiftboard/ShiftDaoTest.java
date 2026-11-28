package ch.shiftboard;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ShiftDaoTest {
    private static Path directory;

    @BeforeClass
    public static void setUp() throws Exception {
        directory = Files.createTempDirectory("shiftboard-test");
        Db.init(directory.resolve("db").toString());
    }

    @AfterClass
    public static void tearDown() {
        Db.close();
    }

    @Test
    public void readsTheNamedShift() throws Exception {
        Shift shift = ShiftDao.byId(17);
        assertNotNull(shift);
        assertEquals("zurich", shift.teamKey);
        assertEquals(Long.valueOf(4L), shift.assigneeId);
        assertEquals("2026-03-02 08:00", shift.start);
    }

    @Test
    public void createsAndConfirmsAShift() throws Exception {
        Shift created = ShiftDao.create(1, 3L, "2026-04-03 08:00", "2026-04-03 17:00");
        assertTrue(created.id > 0);
        assertEquals("planned", created.status);
        Shift confirmed = ShiftDao.confirm(created.id);
        assertEquals("confirmed", confirmed.status);
    }

    @Test
    public void requiresATargetBeforeDeactivatingSomeoneWithUpcomingShifts() throws Exception {
        ShiftDao.create(1, 3L, "2030-01-07 08:00", "2030-01-07 17:00");
        assertTrue(ShiftDao.countUpcoming(3) > 0);

        assertEquals(-2, ShiftDao.deactivate(3, null));
        assertTrue(UserDao.byId(3).active);

        int moved = ShiftDao.deactivate(3, 2L);
        assertTrue(moved > 0);
        assertFalse(UserDao.byId(3).active);
        assertEquals(0, ShiftDao.countUpcoming(3));
        UserDao.setActive(3, true);
    }

    @Test
    public void copiesOnlySelectedAssignees() throws Exception {
        ShiftDao.create(1, 3L, "2026-05-04 23:00", "2026-05-04 23:30");
        ShiftDao.create(1, 4L, "2026-05-05 23:00", "2026-05-05 23:30");

        Set<Long> selected = new HashSet<Long>();
        selected.add(3L);
        ShiftDao.copyWeek("zurich", LocalDate.of(2026, 5, 4), selected);

        boolean foundSelected = false;
        boolean foundOther = false;
        for (Shift shift : ShiftDao.list("zurich", "2026-05-11", "2026-05-18")) {
            if ("2026-05-11 23:00".equals(shift.start) && Long.valueOf(3L).equals(shift.assigneeId)) {
                foundSelected = true;
            }
            if ("2026-05-12 23:00".equals(shift.start) && Long.valueOf(4L).equals(shift.assigneeId)) {
                foundOther = true;
            }
        }
        assertTrue(foundSelected);
        assertFalse(foundOther);
    }
}
