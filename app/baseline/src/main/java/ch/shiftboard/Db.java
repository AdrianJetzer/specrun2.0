package ch.shiftboard;

import org.h2.tools.RunScript;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Simple database access: the whole app shares one connection in autocommit
 * mode. There is no pool, no transaction boundary, no ORM.
 */
public final class Db {
    private static final Logger LOG = Logger.getLogger(Db.class.getName());

    private static Connection connection;

    private Db() {
    }

    public static synchronized void init(String path) {
        try {
            Class.forName("org.h2.Driver");
            close();
            File file = null;
            String url;
            if (path.startsWith("tcp:") || path.startsWith("mem:") || path.startsWith("file:")) {
                url = "jdbc:h2:" + path + ";DB_CLOSE_ON_EXIT=FALSE";
            } else {
                file = new File(path).getAbsoluteFile();
                File parent = file.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw new IllegalStateException("Cannot create database directory " + parent);
                }
                url = "jdbc:h2:file:" + file.getAbsolutePath() + ";DB_CLOSE_ON_EXIT=FALSE";
            }
            connection = DriverManager.getConnection(url, "sa", "");
            migrate();
            SeedData.seedIfEmpty(connection);
            LOG.info("Database ready: " + (file != null ? file.getAbsolutePath() : path));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot initialise database at " + path, e);
        }
    }

    public static Connection connection() {
        if (connection == null) {
            throw new IllegalStateException("Database not initialised");
        }
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "Closing database failed", e);
            }
            connection = null;
        }
    }

    private static void migrate() throws Exception {
        int current = currentVersion();
        int next = current + 1;
        while (true) {
            String resource = "/db/V" + next + "__" + scriptSuffix(next) + ".sql";
            InputStream in = Db.class.getResourceAsStream(resource);
            if (in == null) {
                break;
            }
            RunScript.execute(connection, new InputStreamReader(in, StandardCharsets.UTF_8));
            in.close();
            recordVersion(next);
            LOG.info("Applied database migration V" + next);
            next++;
        }
        if (current == 0 && next == 1) {
            throw new IllegalStateException("No database migrations found");
        }
    }

    private static String scriptSuffix(int version) {
        switch (version) {
            case 1:
                return "grundschema";
            case 2:
                return "ohne-art";
            default:
                return String.valueOf(version);
        }
    }

    private static int currentVersion() throws SQLException {
        boolean hasTable;
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'SCHEMA_VERSION'")) {
            rs.next();
            hasTable = rs.getInt(1) > 0;
        }
        if (!hasTable) {
            return 0;
        }
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(version) FROM schema_version")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void recordVersion(int version) throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("DELETE FROM schema_version");
            st.executeUpdate("INSERT INTO schema_version(version) VALUES(" + version + ")");
        }
    }
}
