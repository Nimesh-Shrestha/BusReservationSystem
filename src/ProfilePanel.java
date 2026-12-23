package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Passenger: view / edit own details and change password. */
final class ProfilePanel extends JPanel implements Refreshable {
    private final JTextField name = UI.field(20), username = UI.field(20), phone = UI.field(20), email = UI.field(20);

    ProfilePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);
        username.setEditable(false);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6); g.anchor = GridBagConstraints.WEST;
        String[] labels = {"Full name", "Username", "Phone (10 digits)", "Email"};
        JComponent[] comps = {name, username, phone, email};
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; form.add(new JLabel(labels[i] + ":"), g);
            g.gridx = 1; form.add(comps[i], g);
        }
        JButton save = UI.button("Save Changes", UI.OK), pw = UI.button("Change Password", UI.ACCENT);
        save.addActionListener(e -> UI.safe(this, this::saveProfile));
        pw.addActionListener(e -> PasswordDialog.change(this, false, Session.userId));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btns.setOpaque(false);
        btns.add(save); btns.add(pw);
        g.gridx = 0; g.gridy = labels.length; g.gridwidth = 2; form.add(btns, g);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(UI.heading("My Profile"), BorderLayout.NORTH);
        holder.add(form, BorderLayout.CENTER);
        add(holder, BorderLayout.NORTH);
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            List<Object[]> r = Db.rows("SELECT full_name, username, phone, email FROM users WHERE user_id=?", Session.userId);
            if (r.isEmpty()) return;
            name.setText(Db.s(r.get(0)[0])); username.setText(Db.s(r.get(0)[1]));
            phone.setText(Db.s(r.get(0)[2])); email.setText(Db.s(r.get(0)[3]));
        });
    }

    private void saveProfile() throws Exception {
        String n = UI.req(name, "Full name"), p = UI.req(phone, "Phone"), m = UI.req(email, "Email");
        UI.checkPhoneEmail(p, m);
        Db.update("UPDATE users SET full_name=?, phone=?, email=? WHERE user_id=?", n, p, m, Session.userId);
        Session.fullName = n;
        UI.info(this, "Profile updated.");
    }
}
