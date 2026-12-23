package ProjectIV;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Database connection. Override with env vars BUS_DB_URL, BUS_DB_USER, BUS_DB_PASS. */
public class DBConnection {
    private static final String URL = env("BUS_DB_URL",
            "jdbc:mysql://localhost:3306/busreservation_v2?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = env("BUS_DB_USER", "root");
    private static final String PASS = env("BUS_DB_PASS", "");

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return v == null ? def : v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** First run only: creates the admin account (admin / admin123). Change the password after logging in. */
    static void ensureDefaultAdmin() throws SQLException {
        if (Db.num(Db.scalar("SELECT COUNT(*) FROM admin")) == 0) {
            Db.update("INSERT INTO admin(username,password_hash,full_name) VALUES(?,?,?)",
                    "admin", PasswordUtil.hash("admin123"), "Administrator");
        }
    }
}
