package ProjectIV;

import javax.swing.*;

/** Admin: add / update / delete buses. */
final class BusManagement extends CrudPanel {
    private final JTextField name = UI.field(14), number = UI.field(14), seats = UI.field(6);
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Normal", "Deluxe", "AC", "VIP", "Tourist"});
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Active", "Inactive"});

    BusManagement() {
        build("Bus Management", new String[]{"ID", "Bus Name", "Bus Number", "Type", "Seats", "Status"},
                new String[]{"Bus Name", "Bus Number", "Bus Type", "Total Seats (1-60)", "Status"},
                new JComponent[]{name, number, type, seats, status});
    }

    @Override protected void load() throws Exception {
        model.setRowCount(0);
        for (Object[] r : Db.rows("SELECT bus_id,bus_name,bus_number,bus_type,total_seats,status FROM bus ORDER BY bus_id"))
            model.addRow(r);
    }

    @Override protected void insert() throws Exception {
        Db.update("INSERT INTO bus(bus_name,bus_number,bus_type,total_seats,status) VALUES(?,?,?,?,?)",
                UI.req(name, "Bus name"), UI.req(number, "Bus number"), type.getSelectedItem(),
                UI.intIn(seats, "Total seats", 1, 60), status.getSelectedItem());
    }

    @Override protected void update(int id) throws Exception {
        int n = UI.intIn(seats, "Total seats", 1, 60);
        long conflicts = Db.num(Db.scalar("SELECT COUNT(*) FROM booking_seat bs JOIN booking b ON b.booking_id=bs.booking_id "
                + "JOIN schedule s ON s.schedule_id=b.schedule_id WHERE s.bus_id=? AND b.status='CONFIRMED' "
                + "AND s.travel_date>=CURDATE() AND bs.seat_no>?", id, n));
        if (conflicts > 0)
            throw new IllegalArgumentException("Upcoming bookings already use seat numbers above " + n + ". Cancel them first.");
        Db.update("UPDATE bus SET bus_name=?, bus_number=?, bus_type=?, total_seats=?, status=? WHERE bus_id=?",
                UI.req(name, "Bus name"), UI.req(number, "Bus number"), type.getSelectedItem(), n, status.getSelectedItem(), id);
    }

    @Override protected void delete(int id) throws Exception { Db.update("DELETE FROM bus WHERE bus_id=?", id); }

    @Override protected void fill(int r) {
        name.setText(cell(r, 1)); number.setText(cell(r, 2)); type.setSelectedItem(cell(r, 3));
        seats.setText(cell(r, 4)); status.setSelectedItem(cell(r, 5));
    }
}
