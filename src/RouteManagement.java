package ProjectIV;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;

/** Admin: routes with their fixed fare. Intermediate stops are managed in {@link StopsPanel}. */
final class RouteManagement extends CrudPanel {
    private final JTextField source = UI.field(14), destination = UI.field(14), distance = UI.field(8),
            duration = UI.field(8), fare = UI.field(8);

    RouteManagement() {
        build("Route Management", new String[]{"ID", "Source", "Destination", "Distance (km)", "Duration (min)", "Fixed Fare (Rs)", "Stops"},
                new String[]{"Source", "Destination", "Distance (km)", "Duration (minutes)", "Fixed fare for full route (Rs)"},
                new JComponent[]{source, destination, distance, duration, fare});
        addButton("Manage Stops", UI.WARN, () -> {
            int id = selectedId();
            StopsPanel.open(this, id, cell(table.convertRowIndexToModel(table.getSelectedRow()), 1) + " to "
                    + cell(table.convertRowIndexToModel(table.getSelectedRow()), 2));
            load();
        });
    }

    @Override protected void load() throws Exception {
        model.setRowCount(0);
        for (Object[] r : Db.rows("SELECT r.route_id, r.source, r.destination, r.distance_km, r.duration_min, r.fixed_fare, "
                + "(SELECT COUNT(*) FROM route_stop s WHERE s.route_id=r.route_id) FROM route r ORDER BY r.route_id"))
            model.addRow(r);
    }

    private String[] names() {
        String s = UI.req(source, "Source"), d = UI.req(destination, "Destination");
        if (s.equalsIgnoreCase(d)) throw new IllegalArgumentException("Source and destination must be different.");
        return new String[]{s, d};
    }

    @Override protected void insert() throws Exception {
        String[] n = names();
        BigDecimal km = UI.positive(distance, "Distance"), f = UI.positive(fare, "Fixed fare");
        int mins = UI.intIn(duration, "Duration", 1, 10080);
        Db.tx(c -> {
            long id = Db.insert(c, "INSERT INTO route(source,destination,distance_km,duration_min,fixed_fare) VALUES(?,?,?,?,?)",
                    n[0], n[1], km, mins, f);
            // origin and destination are always the first and last stop of the route
            Db.update(c, "INSERT INTO route_stop(route_id,stop_name,distance_km,minutes_from_start) VALUES(?,?,0,0)", id, n[0]);
            Db.update(c, "INSERT INTO route_stop(route_id,stop_name,distance_km,minutes_from_start) VALUES(?,?,?,?)", id, n[1], km, mins);
        });
    }

    @Override protected void update(int id) throws Exception {
        String[] n = names();
        BigDecimal km = UI.positive(distance, "Distance"), f = UI.positive(fare, "Fixed fare");
        int mins = UI.intIn(duration, "Duration", 1, 10080);
        List<Object[]> stops = Db.rows("SELECT stop_id, distance_km FROM route_stop WHERE route_id=? ORDER BY distance_km", id);
        if (stops.size() >= 3) {
            BigDecimal lastMiddle = Db.bd(stops.get(stops.size() - 2)[1]);
            if (km.compareTo(lastMiddle) <= 0)
                throw new IllegalArgumentException("Distance must be greater than the last intermediate stop (" + lastMiddle + " km).");
        }
        Db.tx(c -> {
            Db.update(c, "UPDATE route SET source=?, destination=?, distance_km=?, duration_min=?, fixed_fare=? WHERE route_id=?",
                    n[0], n[1], km, mins, f, id);
            Db.update(c, "UPDATE route_stop SET stop_name=?, distance_km=0, minutes_from_start=0 WHERE stop_id=?", n[0], Db.i(stops.get(0)[0]));
            Db.update(c, "UPDATE route_stop SET stop_name=?, distance_km=?, minutes_from_start=? WHERE stop_id=?",
                    n[1], km, mins, Db.i(stops.get(stops.size() - 1)[0]));
        });
    }

    @Override protected void delete(int id) throws Exception { Db.update("DELETE FROM route WHERE route_id=?", id); }

    @Override protected void fill(int r) {
        source.setText(cell(r, 1)); destination.setText(cell(r, 2)); distance.setText(cell(r, 3));
        duration.setText(cell(r, 4)); fare.setText(cell(r, 5));
    }
}
