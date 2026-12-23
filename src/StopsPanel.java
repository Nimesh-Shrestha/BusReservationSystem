package ProjectIV;

import javax.swing.*;
import java.awt.Dialog;
import java.awt.Component;
import java.math.BigDecimal;
import java.util.List;

/**
 * Intermediate stops of one route. The origin (0 km) and destination (route length) are created with the route and
 * are edited in Route Management. The "fare from origin" column shows the automatic fare share of each stop.
 */
final class StopsPanel extends CrudPanel {
    private final int routeId;
    private BigDecimal routeKm = BigDecimal.ONE, fixedFare = BigDecimal.ZERO;
    private final JTextField name = UI.field(14), km = UI.field(8), mins = UI.field(8);

    StopsPanel(int routeId) {
        this.routeId = routeId;
        build("Stops on this route", new String[]{"ID", "Stop", "Distance from origin (km)", "Minutes from start", "Fare from origin"},
                new String[]{"Stop name", "Distance from origin (km)", "Minutes from departure"},
                new JComponent[]{name, km, mins});
    }

    static void open(Component parent, int routeId, String label) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(parent), "Stops - " + label, Dialog.ModalityType.APPLICATION_MODAL);
        StopsPanel p = new StopsPanel(routeId);
        d.setContentPane(p);
        d.setSize(820, 520);
        d.setLocationRelativeTo(parent);
        p.refresh();
        d.setVisible(true);
    }

    @Override protected void load() throws Exception {
        Object[] r = Db.rows("SELECT distance_km, fixed_fare FROM route WHERE route_id=?", routeId).get(0);
        routeKm = Db.bd(r[0]); fixedFare = Db.bd(r[1]);
        model.setRowCount(0);
        for (Object[] s : Db.rows("SELECT stop_id, stop_name, distance_km, minutes_from_start FROM route_stop "
                + "WHERE route_id=? ORDER BY distance_km", routeId)) {
            BigDecimal d = Db.bd(s[2]);
            String f = d.signum() == 0 ? "-" : UI.money(FareCalc.fare(fixedFare, routeKm, BigDecimal.ZERO, d));
            model.addRow(new Object[]{s[0], s[1], d, s[3], f});
        }
    }

    private BigDecimal checkedKm() {
        BigDecimal d = UI.positive(km, "Distance");
        if (d.compareTo(routeKm) >= 0)
            throw new IllegalArgumentException("Distance must be less than the route length (" + routeKm + " km).");
        return d;
    }

    private int checkedMinutes(int stopId) throws Exception {
        int value = UI.intIn(mins, "Minutes", 1, 10080);
        List<Object[]> all = Db.rows("SELECT stop_id, distance_km, minutes_from_start FROM route_stop WHERE route_id=? ORDER BY distance_km", routeId);
        BigDecimal d = checkedKm();
        BigDecimal prevKm = BigDecimal.ZERO, nextKm = routeKm;
        int prevMin = 0, nextMin = Integer.MAX_VALUE;
        for (Object[] r : all) {
            int id = Db.i(r[0]); BigDecimal x = Db.bd(r[1]); int m = Db.i(r[2]);
            if (id == stopId) continue;
            if (x.compareTo(d) < 0 && x.compareTo(prevKm) > 0) { prevKm=x; prevMin=m; }
            if (x.compareTo(d) > 0 && x.compareTo(nextKm) < 0) { nextKm=x; nextMin=m; }
        }
        if (value <= prevMin || value >= nextMin)
            throw new IllegalArgumentException("Stop time must be after the previous stop and before the next stop ("+prevMin+"–"+(nextMin==Integer.MAX_VALUE?"route end":nextMin)+" minutes).");
        return value;
    }

    private void notTerminal(int stopId) throws Exception {
        BigDecimal d = Db.bd(Db.scalar("SELECT distance_km FROM route_stop WHERE stop_id=?", stopId));
        if (d.signum() == 0 || d.compareTo(routeKm) == 0)
            throw new IllegalStateException("The origin and destination stops are edited in Route Management.");
    }

    @Override protected void insert() throws Exception {
        BigDecimal d = checkedKm();
        Db.update("INSERT INTO route_stop(route_id,stop_name,distance_km,minutes_from_start) VALUES(?,?,?,?)",
                routeId, UI.req(name, "Stop name"), d, checkedMinutes(0));
    }

    @Override protected void update(int id) throws Exception {
        notTerminal(id);
        BigDecimal d = checkedKm();
        Db.update("UPDATE route_stop SET stop_name=?, distance_km=?, minutes_from_start=? WHERE stop_id=?",
                UI.req(name, "Stop name"), d, checkedMinutes(id), id);
    }

    @Override protected void delete(int id) throws Exception {
        notTerminal(id);
        Db.update("DELETE FROM route_stop WHERE stop_id=?", id);
    }

    @Override protected void fill(int r) {
        name.setText(cell(r, 1)); km.setText(cell(r, 2)); mins.setText(cell(r, 3));
    }
}
