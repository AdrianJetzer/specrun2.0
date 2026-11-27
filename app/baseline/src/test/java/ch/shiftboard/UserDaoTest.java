package ch.shiftboard;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UserDaoTest {
    private static Path directory;

    @BeforeClass
    public static void setUp() throws Exception {
        directory = Files.createTempDirectory("shiftboard-users-test");
        Db.init(directory.resolve("db").toString());
    }

    @AfterClass
    public static void tearDown() {
        Db.close();
    }

    @Test
    public void deactivatesAndReactivates() throws Exception {
        UserDao.setActive(9, false);
        assertFalse(UserDao.byId(9).active);
        UserDao.setActive(9, true);
        assertTrue(UserDao.byId(9).active);
    }
}
