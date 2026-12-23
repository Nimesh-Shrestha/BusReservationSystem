package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

/** Admin: every booking in the system. View tickets and cancel bookings. */
final class BookingManagement extends JPanel implements Refreshable {
    private final DefaultTableModel model = UI.model("Ticket No", "Passenger", "Bus", "Route", "Date", "Boards at",
            "Gets off at", "Seats", "Fare", "Status", "Booked on");
    private final JTable table = UI.table(model);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "CONFIRMED", "CANCELLED"});
    private final JTextField search = UI.field(16);

    BookingManagement() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton refresh = UI.button("Refresh", UI.GRAY), view = UI.button("View Ticket", UI.ACCENT),
                cancel = UI.button("Cancel Booking", UI.DANGER);
        refresh.addActionListener(e -> refresh());
        view.addActionListener(e -> UI.safe(this, () -> TicketUtil.preview(this, BookingService.getTicket(selectedId(), 0))));
        cancel.addActionListener(e -> UI.safe(this, () -> {
            int id = selectedId();
            if (!UI.confirm(this, "Cancel this booking? The seats become available again.")) return;
            BookingService.cancel(id, 0);
            refresh();
        }));
        statusBox.addActionListener(e -> refresh());
        bar.add(new JLabel("Status:")); bar.add(statusBox);
        bar.add(new JLabel("Search:")); bar.add(search);
        bar.add(refresh); bar.add(view); bar.add(cancel);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.heading("All Bookings"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @SuppressWarnings("unchecked")
    private void filter() {
        String t = search.getText().trim();
        ((TableRowSorter<DefaultTableModel>) table.getRowSorter())
                .setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
    }

    private int selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a booking from the table first.");
        return Ticket.parseNo(model.getValueAt(table.convertRowIndexToModel(r), 0).toString());
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            String status = (String) statusBox.getSelectedItem();
            boolean all = "All".equals(status);
            model.setRowCount(0);
            for (Object[] r : all ? Db.rows(sql(false)) : Db.rows(sql(true), status)) {
                r[8] = UI.money(Db.bd(r[8]));
                r[10] = Db.s(r[10]).substring(0, 16);
                model.addRow(r);
            }
        });
    }

    private String sql(boolean byStatus) {
        return "SELECT CONCAT('BR', LPAD(b.booking_id, 6, '0')), CONCAT(u.full_name,' (',u.username,')'), "
                + "CONCAT(bus.bus_name,' (',bus.bus_number,')'), CONCAT(r.source,' to ',r.destination), s.travel_date, "
                + "CONCAT(b.from_stop,' ', TIME_FORMAT(b.board_at,'%H:%i')), CONCAT(b.to_stop,' ', TIME_FORMAT(b.alight_at,'%H:%i')), "
                + "(SELECT GROUP_CONCAT(seat_no ORDER BY seat_no SEPARATOR ', ') FROM booking_seat WHERE booking_id=b.booking_id), "
                + "b.total_fare, b.status, b.booked_at "
                + "FROM booking b JOIN users u ON u.user_id=b.user_id JOIN schedule s ON s.schedule_id=b.schedule_id "
                + "JOIN bus ON bus.bus_id=s.bus_id JOIN route r ON r.route_id=s.route_id "
                + (byStatus ? "WHERE b.status=? " : "") + "ORDER BY b.booking_id DESC";
    }
}
