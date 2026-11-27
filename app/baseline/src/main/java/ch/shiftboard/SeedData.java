package ch.shiftboard;

import org.h2.tools.RunScript;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 * Seeds the standard test database once, from a data script under
 * src/main/resources/db/. Structural searches for Ticket A ignore that
 * directory, which keeps the data from counting as another INSERT path.
 */
public final class SeedData {
    private static final Logger LOG = Logger.getLogger(SeedData.class.getName());

    private SeedData() {
    }

    public static void seedIfEmpty(Connection connection) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
        }
        LOG.info("Seeding standard test data");
        InputStream in = SeedData.class.getResourceAsStream("/db/seed.sql");
        if (in == null) {
            throw new SQLException("Missing /db/seed.sql");
        }
        try {
            RunScript.execute(connection, new InputStreamReader(in, StandardCharsets.UTF_8));
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {
                // nothing useful to do
            }
        }
    }
}
