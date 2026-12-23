package ProjectIV;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Tiny JDBC helper. Always uses prepared statements. Date/time columns come back as Strings. */
final class Db {
    private Db() {}

    static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    interface Tx { void run(Connection c) throws Exception; }

    private static PreparedStatement prep(Connection c, String sql, boolean keys, Object[] p) throws SQLException {
        PreparedStatement ps = keys ? c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) : c.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) {
            Object v = p[i];
            if (v instanceof LocalDateTime dt) v = dt.format(DT);
            else if (v instanceof LocalDate || v instanceof LocalTime) v = v.toString();
            ps.setObject(i + 1, v);
        }
        return ps;
    }

    static List<Object[]> rows(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = prep(c, sql, false, p); ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            List<Object[]> out = new ArrayList<>();
            while (rs.next()) {
                Object[] r = new Object[n];
                for (int i = 1; i <= n; i++) {
                    int t = md.getColumnType(i);
                    boolean temporal = t == Types.DATE || t == Types.TIME || t == Types.TIMESTAMP;
                    r[i - 1] = temporal ? rs.getString(i) : rs.getObject(i);
                }
                out.add(r);
            }
            return out;
        }
    }

    static List<Object[]> rows(String sql, Object... p) throws SQLException {
        try (Connection c = DBConnection.getConnection()) { return rows(c, sql, p); }
    }

    static Object scalar(String sql, Object... p) throws SQLException {
        List<Object[]> r = rows(sql, p);
        return r.isEmpty() ? null : r.get(0)[0];
    }

    static int update(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = prep(c, sql, false, p)) { return ps.executeUpdate(); }
    }

    static int update(String sql, Object... p) throws SQLException {
        try (Connection c = DBConnection.getConnection()) { return update(c, sql, p); }
    }

    static long insert(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = prep(c, sql, true, p)) {
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getLong(1) : -1; }
        }
    }

    static long insert(String sql, Object... p) throws SQLException {
        try (Connection c = DBConnection.getConnection()) { return insert(c, sql, p); }
    }

    /** Runs the body in one transaction (commit on success, rollback on any exception). */
    static void tx(Tx body) throws Exception {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try { body.run(c); c.commit(); }
            catch (Exception e) { c.rollback(); throw e; }
        }
    }

    // ---- value helpers ----
    static int i(Object o) { return o == null ? 0 : ((Number) o).intValue(); }
    static long num(Object o) { return o == null ? 0 : ((Number) o).longValue(); }
    static String s(Object o) { return o == null ? "" : o.toString(); }
    static BigDecimal bd(Object o) { return o == null ? BigDecimal.ZERO : (o instanceof BigDecimal b ? b : new BigDecimal(o.toString())); }
}
