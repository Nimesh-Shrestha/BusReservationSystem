package ProjectIV;

import javax.swing.*;
import java.awt.*;

/** Change-password and reset-password dialogs. */
final class PasswordDialog {
    private PasswordDialog() {}

    static void change(Component parent, boolean admin, int id) {
        JPasswordField oldP = new JPasswordField(16), newP = new JPasswordField(16), conf = new JPasswordField(16);
        Object[] msg = {"Current password:", oldP, "New password (min 6 characters):", newP, "Confirm new password:", conf};
        if (JOptionPane.showConfirmDialog(parent, msg, "Change Password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        UI.safe(parent, () -> {
            String table = admin ? "admin" : "users", col = admin ? "admin_id" : "user_id";
            String current = Db.s(Db.scalar("SELECT password_hash FROM " + table + " WHERE " + col + "=?", id));
            if (!PasswordUtil.verify(new String(oldP.getPassword()), current))
                throw new IllegalArgumentException("Current password is incorrect.");
            String np = new String(newP.getPassword());
            if (np.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
            if (!np.equals(new String(conf.getPassword()))) throw new IllegalArgumentException("Passwords do not match.");
            Db.update("UPDATE " + table + " SET password_hash=? WHERE " + col + "=?", PasswordUtil.hash(np), id);
            UI.info(parent, "Password changed successfully.");
        });
    }

    /** Admin sets a new password for a user. Returns the new password hash, or null if cancelled. */
    static String askNewHash(Component parent, String username) {
        JPasswordField p = new JPasswordField(16);
        Object[] msg = {"New password for '" + username + "' (min 6 characters):", p};
        if (JOptionPane.showConfirmDialog(parent, msg, "Reset Password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        String np = new String(p.getPassword());
        if (np.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
        return PasswordUtil.hash(np);
    }
}
