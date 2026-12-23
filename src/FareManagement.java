package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Admin: the fixed fare of each route, plus a live calculator for any boarding / get-off pair. */
final class FareManagement extends JPanel implements Refreshable {
    private final javax.swing.table.DefaultTableModel model = UI.model("ID", "Route", "Distance (km)", "Fixed fare (Rs)", "Rate per km (Rs)");
    private final JTable table = UI.table(model);
    private final JTextField fareField = UI.field(10);
    private final JComboBox<String> fromBox = new JComboBox<>(), toBox = new JComboBox<>();
    private final JLabel result = new JLabel("Select a route to preview fares.");
    private final Map<String, BigDecimal> stopKm = new LinkedHashMap<>();
    private BigDecimal routeKm = BigDecimal.ONE, fixed = BigDecimal.ZERO;
    private boolean adjusting;

    FareManagement() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);

        JPanel edit = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        edit.setOpaque(false);
        JButton save = UI.button("Update Fixed Fare", UI.ACCENT), refresh = UI.button("Refresh", UI.GRAY);
        save.addActionListener(e -> UI.safe(this, this::saveFare));
        refresh.addActionListener(e -> refresh());
        edit.add(new JLabel("Fixed fare for the selected route (Rs):")); edit.add(fareField); edit.add(save); edit.add(refresh);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.heading("Fare Management"), BorderLayout.NORTH);
        north.add(edit, BorderLayout.CENTER);

        JPanel calc = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        calc.setBorder(BorderFactory.createTitledBorder("Fare calculator (uses the selected route)"));
        calc.setOpaque(false);
        calc.add(new JLabel("Board at:")); calc.add(fromBox);
        calc.add(new JLabel("Get off at:")); calc.add(toBox);
        result.setFont(UI.BOLD); result.setForeground(UI.PRIMARY);
        calc.add(result);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) UI.safe(this, this::routeSelected);
        });
        fromBox.addActionListener(e -> { if (!adjusting) calculate(); });
        toBox.addActionListener(e -> { if (!adjusting) calculate(); });

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(calc, BorderLayout.SOUTH);
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            model.setRowCount(0);
            for (Object[] r : Db.rows("SELECT route_id, CONCAT(source,' to ',destination), distance_km, fixed_fare, "
                    + "ROUND(fixed_fare/distance_km, 2) FROM route ORDER BY route_id"))
                model.addRow(r);
        });
    }

    private int routeId() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a route from the table first.");
        return Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(r), 0).toString());
    }

    private void saveFare() throws Exception {
        int id = routeId();
        Db.update("UPDATE route SET fixed_fare=? WHERE route_id=?", UI.positive(fareField, "Fixed fare"), id);
        refresh();
        UI.info(this, "Fixed fare updated. Every boarding/get-off combination on this route now uses the new fare.");
    }

    private void routeSelected() throws Exception {
        int id = routeId();
        Object[] r = Db.rows("SELECT distance_km, fixed_fare FROM route WHERE route_id=?", id).get(0);
        routeKm = Db.bd(r[0]); fixed = Db.bd(r[1]);
        fareField.setText(fixed.toPlainString());
        stopKm.clear();
        List<Object[]> stops = Db.rows("SELECT stop_name, distance_km FROM route_stop WHERE route_id=? ORDER BY distance_km", id);
        adjusting = true;
        fromBox.removeAllItems(); toBox.removeAllItems();
        for (Object[] s : stops) {
            stopKm.put(Db.s(s[0]), Db.bd(s[1]));
            fromBox.addItem(Db.s(s[0])); toBox.addItem(Db.s(s[0]));
        }
        if (toBox.getItemCount() > 0) toBox.setSelectedIndex(toBox.getItemCount() - 1);
        adjusting = false;
        calculate();
    }

    private void calculate() {
        String f = (String) fromBox.getSelectedItem(), t = (String) toBox.getSelectedItem();
        if (f == null || t == null) return;
        BigDecimal a = stopKm.get(f), b = stopKm.get(t);
        if (b.compareTo(a) <= 0) { result.setText("Get-off stop must come after the boarding stop."); return; }
        BigDecimal km = b.subtract(a);
        BigDecimal fare = FareCalc.fare(fixed, routeKm, a, b);
        result.setText(UI.money(fare) + "   (" + km.setScale(0, RoundingMode.HALF_UP) + " km of " + routeKm.setScale(0, RoundingMode.HALF_UP) + " km)");
    }
}
