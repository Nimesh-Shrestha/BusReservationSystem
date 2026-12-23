package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Passenger self-registration. */
public class RegisterUI extends JDialog {
    private final JTextField txtFullName = UI.field(20), txtUsername = UI.field(20), txtPhone = UI.field(20), txtEmail = UI.field(20);
    private final JPasswordField txtPassword = new JPasswordField(20), txtConfirm = new JPasswordField(20);

    public RegisterUI(Window owner) {
        super(owner, "User Registration", ModalityType.APPLICATION_MODAL);
        JLabel title = new JLabel("Create your account");
        title.setFont(UI.TITLE); title.setForeground(UI.PRIMARY);
        title.setBorder(new EmptyBorder(16, 20, 4, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(8, 20, 16, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6); g.anchor = GridBagConstraints.WEST; g.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Full name", "Username", "Password", "Confirm password", "Phone (10 digits)", "Email"};
        JComponent[] comps = {txtFullName, txtUsername, txtPassword, txtConfirm, txtPhone, txtEmail};
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0; form.add(new JLabel(labels[i] + ":"), g);
            g.gridx = 1; g.weightx = 1; form.add(comps[i], g);
        }
        JButton reg = UI.button("Register", UI.OK), cancel = UI.button("Cancel", UI.GRAY);
        reg.addActionListener(e -> UI.safe(this, this::registerUser));
        cancel.addActionListener(e -> dispose());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        btns.add(reg); btns.add(cancel);
        g.gridx = 0; g.gridy = labels.length; g.gridwidth = 2; form.add(btns, g);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void registerUser() throws Exception {
        String name = UI.req(txtFullName, "Full name"), user = UI.req(txtUsername, "Username");
        String pass = new String(txtPassword.getPassword()), conf = new String(txtConfirm.getPassword());
        String phone = UI.req(txtPhone, "Phone number"), email = UI.req(txtEmail, "Email");
        if (!UI.USERNAME.matcher(user).matches())
            throw new IllegalArgumentException("Username must be 4-30 characters (letters, digits, _ or .).");
        if (pass.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (!pass.equals(conf)) throw new IllegalArgumentException("Passwords do not match.");
        UI.checkPhoneEmail(phone, email);
        if (Db.num(Db.scalar("SELECT COUNT(*) FROM users WHERE username=?", user)) > 0)
            throw new IllegalArgumentException("Username already exists.");
        if (Db.num(Db.scalar("SELECT COUNT(*) FROM users WHERE email=?", email)) > 0)
            throw new IllegalArgumentException("An account with this email already exists.");
        Db.update("INSERT INTO users(full_name,username,password_hash,phone,email) VALUES(?,?,?,?,?)",
                name, user, PasswordUtil.hash(pass), phone, email);
        UI.info(this, "Registration successful. You can now log in.");
        dispose();
    }
}
