package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/** Passenger view of the complete stop-to-stop fare table for the selected scheduled bus. */
final class FareTableDialog extends JDialog {
    FareTableDialog(Window owner, Trip trip) throws java.sql.SQLException {
        super(owner, "Fare Table - " + trip.busName(), ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(UI.BG);

        JPanel head = UI.roundPanel(UI.PRIMARY, 18);
        head.setLayout(new BorderLayout(6, 6));
        head.setBorder(new EmptyBorder(15, 18, 15, 18));
        JLabel title = new JLabel("Fare table • " + esc(trip.busName()));
        title.setForeground(Color.WHITE); title.setFont(UI.BOLD.deriveFont(19f));
        JLabel meta = new JLabel(esc(trip.busNumber()) + "  •  " + esc(trip.busType()) + "  •  " + esc(trip.route()) +
                "  •  Travel date " + esc(trip.date()));
        meta.setForeground(new Color(0xD8E6F2));
        head.add(title, BorderLayout.NORTH); head.add(meta, BorderLayout.CENTER);

        JTable table = UI.table(UI.model("Boarding stop", "Get-off stop", "Distance", "Fare per seat"));
        table.setRowHeight(32);
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

        List<Object[]> route = Db.rows("SELECT r.distance_km, r.fixed_fare, r.source, r.destination " +
                "FROM route r JOIN schedule s ON s.route_id=r.route_id WHERE s.schedule_id=?", trip.scheduleId());
        if (route.isEmpty()) throw new IllegalStateException("Route information for this bus is no longer available.");
        BigDecimal routeKm = Db.bd(route.get(0)[0]);
        BigDecimal fixedFare = Db.bd(route.get(0)[1]);
        List<Object[]> stops = Db.rows("SELECT stop_name, distance_km, minutes_from_start FROM route_stop " +
                "WHERE route_id=(SELECT route_id FROM schedule WHERE schedule_id=?) ORDER BY distance_km", trip.scheduleId());

        for (int i = 0; i < stops.size(); i++) {
            for (int j = i + 1; j < stops.size(); j++) {
                String from = Db.s(stops.get(i)[0]);
                String to = Db.s(stops.get(j)[0]);
                BigDecimal a = Db.bd(stops.get(i)[1]);
                BigDecimal b = Db.bd(stops.get(j)[1]);
                BigDecimal km = b.subtract(a);
                BigDecimal fare = FareCalc.fare(fixedFare, routeKm, a, b);
                model.addRow(new Object[]{from, to, km.stripTrailingZeros().toPlainString() + " km", UI.money(fare)});
            }
        }

        JPanel summary = UI.surface();
        summary.setLayout(new GridLayout(1, 4, 10, 0));
        summary.setBorder(new CompoundBorder(new LineBorder(UI.BORDER), new EmptyBorder(10, 12, 10, 12)));
        summary.add(stat("Full route", UI.money(fixedFare)));
        summary.add(stat("Stops", String.valueOf(stops.size())));
        summary.add(stat("Selected journey", trip.fromStop() + " → " + trip.toStop()));
        summary.add(stat("Your fare", UI.money(trip.farePerSeat())));

        JLabel note = UI.muted("Fares are derived from the administrator's fixed full-route fare and the distance between stops.");
        JPanel south = new JPanel(new BorderLayout(8, 8)); south.setOpaque(false);
        south.add(summary, BorderLayout.CENTER); south.add(note, BorderLayout.SOUTH);

        JButton close = UI.outlineButton("Close");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); buttons.setOpaque(false); buttons.add(close);

        root.add(head, BorderLayout.NORTH);
        root.add(UI.scroll(table), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8, 8)); bottom.setOpaque(false); bottom.add(south, BorderLayout.CENTER); bottom.add(buttons, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JLabel stat(String a, String b) {
        JLabel l = new JLabel("<html><span style='color:#64748B'>" + esc(a) + "</span><br><b>" + esc(b) + "</b></html>");
        l.setForeground(UI.TEXT); return l;
    }
    private static String esc(String s) { return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
}
