package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

/** Admin: registered passengers. Block / unblock, reset password, delete (only if they have no bookings). */
final class UserManagement extends JPanel implements Refreshable {
    private final DefaultTableModel model = UI.model("ID", "Full name", "Username", "Phone", "Email", "Status", "Registered");
    private final JTable table = UI.table(model);
    private final JTextField search = UI.field(16);

    UserManagement() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton toggle = UI.button("Block / Unblock", UI.WARN), reset = UI.button("Reset Password", UI.ACCENT),
                del = UI.button("Delete", UI.DANGER), refresh = UI.button("Refresh", UI.GRAY);
        toggle.addActionListener(e -> UI.safe(this, this::toggleStatus));
        reset.addActionListener(e -> UI.safe(this, this::resetPassword));
        del.addActionListener(e -> UI.safe(this, this::deleteUser));
        refresh.addActionListener(e -> refresh());
        bar.add(new JLabel("Search:")); bar.add(search);
        bar.add(toggle); bar.add(reset); bar.add(del); bar.add(refresh);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.heading("User Management"), BorderLayout.NORTH);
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

    private int modelRow() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a user from the table first.");
        return table.convertRowIndexToModel(r);
    }

    private int selectedId() { return Integer.parseInt(model.getValueAt(modelRow(), 0).toString()); }

    @Override public void refresh() {
        UI.safe(this, () -> {
            model.setRowCount(0);
            for (Object[] r : Db.rows("SELECT user_id, full_name, username, phone, email, status, created_at FROM users ORDER BY user_id")) {
                r[6] = Db.s(r[6]).substring(0, 16);
                model.addRow(r);
            }
        });
    }

    private void toggleStatus() throws Exception {
        int id = selectedId();
        boolean blocked = "Blocked".equals(model.getValueAt(modelRow(), 5).toString());
        Db.update("UPDATE users SET status=? WHERE user_id=?", blocked ? "Active" : "Blocked", id);
        refresh();
    }

    private void resetPassword() throws Exception {
        int id = selectedId();
        String hash = PasswordDialog.askNewHash(this, model.getValueAt(modelRow(), 2).toString());
        if (hash == null) return;
        Db.update("UPDATE users SET password_hash=? WHERE user_id=?", hash, id);
        UI.info(this, "Password has been reset.");
    }

    private void deleteUser() throws Exception {
        int id = selectedId();
        if (Db.num(Db.scalar("SELECT COUNT(*) FROM booking WHERE user_id=?", id)) > 0)
            throw new IllegalStateException("This user has bookings, so the account can't be deleted. Block the account instead.");
        if (!UI.confirm(this, "Delete this user permanently?")) return;
        Db.update("DELETE FROM users WHERE user_id=?", id);
        refresh();
    }
}
