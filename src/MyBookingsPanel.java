package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Passenger: booking history, cancel a booking, view / print / download a ticket. */
final class MyBookingsPanel extends JPanel implements Refreshable {
    private final DefaultTableModel model = UI.model("Ticket No", "Bus", "Route", "Boards at", "Gets off at",
            "Travel date", "Seats", "Fare", "Status");
    private final JTable table = UI.table(model);

    MyBookingsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);
        JButton view = UI.button("View / Print Ticket", UI.ACCENT), dl = UI.button("Download Ticket", UI.OK),
                cancel = UI.button("Cancel Booking", UI.DANGER), refresh = UI.button("Refresh", UI.GRAY);
        view.addActionListener(e -> UI.safe(this, () -> TicketUtil.preview(this, ticket())));
        dl.addActionListener(e -> UI.safe(this, () -> TicketUtil.save(this, ticket())));
        cancel.addActionListener(e -> UI.safe(this, this::cancelBooking));
        refresh.addActionListener(e -> refresh());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        bar.add(view); bar.add(dl); bar.add(cancel); bar.add(refresh);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.heading("My Bookings"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JLabel note = new JLabel("Bookings can be cancelled up to " + BookingService.CANCEL_CUTOFF_MIN + " minutes before boarding.");
        note.setForeground(UI.GRAY);
        add(note, BorderLayout.SOUTH);
    }

    private int selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a booking from the table first.");
        return Ticket.parseNo(model.getValueAt(table.convertRowIndexToModel(r), 0).toString());
    }

    private Ticket ticket() throws Exception { return BookingService.getTicket(selectedId(), Session.userId); }

    private void cancelBooking() throws Exception {
        int id = selectedId();
        if (!UI.confirm(this, "Cancel this booking?")) return;
        BookingService.cancel(id, Session.userId);
        UI.info(this, "Booking cancelled.");
        refresh();
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            model.setRowCount(0);
            for (Object[] r : Db.rows("SELECT CONCAT('BR', LPAD(b.booking_id, 6, '0')), CONCAT(bus.bus_name,' (',bus.bus_number,')'), "
                    + "CONCAT(r.source,' to ',r.destination), CONCAT(b.from_stop,' ', TIME_FORMAT(b.board_at,'%H:%i')), "
                    + "CONCAT(b.to_stop,' ', TIME_FORMAT(b.alight_at,'%H:%i')), s.travel_date, "
                    + "(SELECT GROUP_CONCAT(seat_no ORDER BY seat_no SEPARATOR ', ') FROM booking_seat WHERE booking_id=b.booking_id), "
                    + "b.total_fare, b.status FROM booking b JOIN schedule s ON s.schedule_id=b.schedule_id "
                    + "JOIN bus ON bus.bus_id=s.bus_id JOIN route r ON r.route_id=s.route_id "
                    + "WHERE b.user_id=? ORDER BY b.booking_id DESC", Session.userId)) {
                r[7] = UI.money(Db.bd(r[7]));
                model.addRow(r);
            }
        });
    }
}
