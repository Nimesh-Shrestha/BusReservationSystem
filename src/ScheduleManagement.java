package ProjectIV;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Admin: schedule a bus on a route for a date and departure time. */
final class ScheduleManagement extends CrudPanel {
    private final JComboBox<UI.Item> bus = new JComboBox<>(), route = new JComboBox<>();
    private final JTextField date = UI.field(10), time = UI.field(6);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Active", "Cancelled"});

    ScheduleManagement() {
        build("Schedule Management", new String[]{"ID", "Bus", "Route", "Date", "Departure", "Status", "Bookings"},
                new String[]{"Bus", "Route", "Travel date (yyyy-MM-dd)", "Departure time (HH:mm)", "Status"},
                new JComponent[]{bus, route, date, time, status});
    }

    @Override protected void load() throws Exception {
        UI.loadItems(bus, "SELECT bus_id, CONCAT(bus_name,' (',bus_number,')') FROM bus WHERE status='Active' ORDER BY bus_name");
        UI.loadItems(route, "SELECT route_id, CONCAT(source,' to ',destination) FROM route ORDER BY source, destination");
        model.setRowCount(0);
        for (Object[] r : Db.rows("SELECT s.schedule_id, CONCAT(b.bus_name,' (',b.bus_number,')'), CONCAT(r.source,' to ',r.destination), "
                + "s.travel_date, TIME_FORMAT(s.departure_time,'%H:%i'), s.status, "
                + "(SELECT COUNT(*) FROM booking k WHERE k.schedule_id=s.schedule_id AND k.status='CONFIRMED') "
                + "FROM schedule s JOIN bus b ON b.bus_id=s.bus_id JOIN route r ON r.route_id=s.route_id "
                + "ORDER BY s.travel_date DESC, s.departure_time"))
            model.addRow(r);
    }

    private Object[] values() {
        LocalDate d = LocalDate.parse(UI.req(date, "Travel date"));
        LocalTime t = LocalTime.parse(UI.req(time, "Departure time"));
        if (d.isBefore(LocalDate.now())) throw new IllegalArgumentException("Travel date cannot be in the past.");
        if (d.equals(LocalDate.now()) && t.isBefore(LocalTime.now()) && "Active".equals(status.getSelectedItem()))
            throw new IllegalArgumentException("An active schedule for today must have a future departure time.");
        return new Object[]{UI.selectedId(bus), UI.selectedId(route), d, t, status.getSelectedItem()};
    }

    @Override protected void insert() throws Exception {
        Object[] v = values();
        int routeId = (Integer)v[1];
        long stops = Db.num(Db.scalar("SELECT COUNT(*) FROM route_stop WHERE route_id=?", routeId));
        if (stops < 2) throw new IllegalStateException("This route is not ready for publishing. It must have an origin and destination stop.");
        Db.update("INSERT INTO schedule(bus_id,route_id,travel_date,departure_time,status) VALUES(?,?,?,?,?)", v);
    }

    @Override protected void update(int id) throws Exception {
        Object[] v = values();
        int routeId = (Integer)v[1];
        long stops = Db.num(Db.scalar("SELECT COUNT(*) FROM route_stop WHERE route_id=?", routeId));
        if (stops < 2) throw new IllegalStateException("This route is not ready for publishing. It must have an origin and destination stop.");
        Db.update("UPDATE schedule SET bus_id=?, route_id=?, travel_date=?, departure_time=?, status=? WHERE schedule_id=?",
                v[0], v[1], v[2], v[3], v[4], id);
    }

    @Override protected void delete(int id) throws Exception {
        Db.update("DELETE FROM schedule WHERE schedule_id=?", id);
    }

    @Override protected void fill(int r) throws Exception {
        List<Object[]> x = Db.rows("SELECT bus_id, route_id FROM schedule WHERE schedule_id=?", Integer.parseInt(cell(r, 0)));
        if (x.isEmpty()) return;
        UI.select(bus, Db.i(x.get(0)[0])); UI.select(route, Db.i(x.get(0)[1]));
        date.setText(cell(r, 3)); time.setText(cell(r, 4)); status.setSelectedItem(cell(r, 5));
    }
}
