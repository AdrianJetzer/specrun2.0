package ch.shiftboard;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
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
        assertEquals("primary", shift.kind);
    }

    @Test
    public void createsAndConfirmsAShift() throws Exception {
        Shift created = ShiftDao.create(1, 3L, "business", "2026-04-03 08:00", "2026-04-03 17:00");
        assertTrue(created.id > 0);
        assertEquals("planned", created.status);
        Shift confirmed = ShiftDao.confirm(created.id);
        assertEquals("confirmed", confirmed.status);
    }
}
