package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.regex.Pattern;

/** Base for the admin "form + table + Add/Update/Delete" screens. Subclasses only supply the SQL. */
abstract class CrudPanel extends JPanel implements Refreshable {
    protected DefaultTableModel model;
    protected JTable table;
    protected JComponent[] inputs;
    private final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JLabel status = new JLabel(" ");
    private final JTextField search = UI.field(16);

    protected abstract void load() throws Exception;
    protected abstract void insert() throws Exception;
    protected abstract void update(int id) throws Exception;
    protected abstract void delete(int id) throws Exception;
    protected abstract void fill(int modelRow) throws Exception;

    protected void build(String heading, String[] cols, String[] labels, JComponent[] in) {
        this.inputs = in;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(UI.heading(heading), BorderLayout.NORTH);
        north.add(UI.form(labels, in), BorderLayout.CENTER);

        bar.setOpaque(false);
        addButton("Add", UI.OK, () -> { insert(); done("Added successfully."); });
        addButton("Update", UI.ACCENT, () -> { update(selectedId()); done("Updated successfully."); });
        addButton("Delete", UI.DANGER, () -> {
            int id = selectedId();
            if (!UI.confirm(this, "Delete the selected record?")) return;
            delete(id);
            done("Deleted.");
        });
        addButton("Clear", UI.GRAY, this::clear);
        addButton("Refresh", UI.GRAY, this::load);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchRow.setOpaque(false);
        searchRow.add(new JLabel("Search:")); searchRow.add(search);
        status.setForeground(UI.OK); searchRow.add(status);
        JPanel south = new JPanel(new GridLayout(2, 1));
        south.setOpaque(false); south.add(bar); south.add(searchRow);
        north.add(south, BorderLayout.SOUTH);

        model = UI.model(cols);
        table = UI.table(model);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) UI.safe(this, () -> fill(table.convertRowIndexToModel(r)));
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    protected void addButton(String text, Color color, UI.Action a) {
        JButton b = UI.button(text, color);
        b.addActionListener(e -> UI.safe(this, a));
        bar.add(b);
    }

    @SuppressWarnings("unchecked")
    private void applyFilter() {
        String t = search.getText().trim();
        ((TableRowSorter<DefaultTableModel>) table.getRowSorter())
                .setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
    }

    @Override public void refresh() { UI.safe(this, this::load); }

    protected void done(String message) throws Exception {
        clear();
        load();
        status.setText(message);
    }

    protected void clear() {
        for (JComponent c : inputs) {
            if (c instanceof JTextComponent t) t.setText("");
            else if (c instanceof JComboBox<?> b && b.getItemCount() > 0) b.setSelectedIndex(0);
        }
        table.clearSelection();
        status.setText(" ");
    }

    protected int selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a record from the table first.");
        return Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(r), 0).toString());
    }

    protected String cell(int row, int col) {
        Object o = model.getValueAt(row, col);
        return o == null ? "" : o.toString();
    }
}
