package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Shared visual system, validation, dialogs and reusable widgets. */
final class UI {
    private UI() {}

    // Modern navy + teal visual language. Kept centralized so the whole application stays consistent.
    static final Color PRIMARY = new Color(0x0F2742);
    static final Color PRIMARY_2 = new Color(0x173E63);
    static final Color ACCENT = new Color(0x0EA5A4);
    static final Color ACCENT_DARK = new Color(0x087F7E);
    static final Color OK = new Color(0x16A34A);
    static final Color DANGER = new Color(0xDC3545);
    static final Color WARN = new Color(0xF59E0B);
    static final Color GRAY = new Color(0x64748B);
    static final Color BG = new Color(0xF6F8FB);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xE2E8F0);
    static final Color TEXT = new Color(0x172033);
    static final Color MUTED = new Color(0x64748B);
    static final Color SOFT = new Color(0xECFDFB);
    static final Color SIDEBAR_BTN = new Color(0x173552);

    static final Font BASE = new Font("SansSerif", Font.PLAIN, 13);
    static final Font SMALL = BASE.deriveFont(12f);
    static final Font BOLD = BASE.deriveFont(Font.BOLD);
    static final Font TITLE = BASE.deriveFont(Font.BOLD, 22f);
    static final Font HERO = BASE.deriveFont(Font.BOLD, 30f);
    static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    static final Pattern PHONE = Pattern.compile("\\d{10}");
    static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.]{4,30}");

    interface Action { void run() throws Exception; }

    static void init() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.font", BOLD);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createEmptyBorder());
        for (String k : new String[]{"Label","TextField","PasswordField","ComboBox","Table","TabbedPane",
                "TextArea","CheckBox","Spinner","RadioButton","OptionPane.messageFont","OptionPane.buttonFont"})
            UIManager.put(k.contains(".") ? k : k + ".font", BASE);
    }

    static void safe(Component parent, Action a) {
        try { a.run(); }
        catch (NumberFormatException e) { warn(parent, "Please enter a valid number."); }
        catch (DateTimeParseException e) { warn(parent, "Invalid date or time. Use yyyy-MM-dd for dates and HH:mm for times."); }
        catch (IllegalArgumentException | IllegalStateException e) { warn(parent, e.getMessage()); }
        catch (Exception e) {
            e.printStackTrace();
            String m = String.valueOf(e.getMessage()), low = m.toLowerCase();
            if (low.contains("duplicate entry")) m = "That value already exists. Please use a different one.";
            else if (low.contains("foreign key")) m = "This record is linked to other data and cannot be changed or deleted.";
            else if (e instanceof SQLException && (low.contains("communications link") || low.contains("connection refused")
                    || low.contains("access denied") || low.contains("unknown database") || low.contains("no suitable driver")))
                m = "Cannot connect to the database. Check MySQL, schema.sql, Connector/J and your credentials.\n\n" + m;
            error(parent, m);
        }
    }

    static void info(Component p, String m) { JOptionPane.showMessageDialog(p, m, "Information", JOptionPane.INFORMATION_MESSAGE); }
    static void warn(Component p, String m) { JOptionPane.showMessageDialog(p, m, "Please check", JOptionPane.WARNING_MESSAGE); }
    static void error(Component p, String m) { JOptionPane.showMessageDialog(p, m, "Error", JOptionPane.ERROR_MESSAGE); }
    static boolean confirm(Component p, String m) {
        return JOptionPane.showConfirmDialog(p, m, "Please confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE); b.setFont(BOLD);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton outlineButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BOLD); b.setForeground(PRIMARY); b.setBackground(Color.WHITE);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(8, 14, 8, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton navButton(String icon, String text) {
        JButton b = new JButton("<html><span style='font-size:15px'>" + icon + "</span>&nbsp;&nbsp;" + text + "</html>");
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(0xDCE8F5));
        b.setBackground(PRIMARY);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JTextField field(int cols) {
        JTextField f = new JTextField(cols);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(7, 9, 7, 9)));
        f.setBackground(Color.WHITE);
        return f;
    }

    static JPasswordField passwordField(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(7, 9, 7, 9)));
        f.setBackground(Color.WHITE);
        return f;
    }

    static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE); l.setForeground(PRIMARY);
        return l;
    }

    static JLabel subheading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD); l.setForeground(TEXT);
        return l;
    }

    static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL); l.setForeground(MUTED);
        return l;
    }

    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(34);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setBackground(Color.WHITE);
        t.setForeground(TEXT);
        t.setFont(BASE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.getTableHeader().setFont(BOLD);
        t.getTableHeader().setPreferredSize(new Dimension(0, 38));
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        // Keep first column left-aligned; center is applied selectively by callers when needed.
        return t;
    }

    static JScrollPane scroll(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(new LineBorder(BORDER));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6); g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            int col = (i % 2) * 2, row = i / 2;
            g.gridx = col; g.gridy = row; g.weightx = 0; g.fill = GridBagConstraints.NONE;
            p.add(new JLabel(labels[i] + ":"), g);
            g.gridx = col + 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            p.add(fields[i], g);
        }
        return p;
    }

    static JPanel card(String title, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(color);
        p.setBorder(new EmptyBorder(15, 18, 15, 18));
        JLabel t = new JLabel(title); t.setForeground(new Color(0xE8F1FA)); t.setFont(SMALL.deriveFont(Font.BOLD));
        JLabel v = new JLabel(value); v.setForeground(Color.WHITE); v.setFont(BASE.deriveFont(Font.BOLD, 25f));
        p.add(t, BorderLayout.NORTH); p.add(v, BorderLayout.CENTER);
        return p;
    }

    static JPanel surface() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(16, 16, 16, 16)));
        return p;
    }

    static JPanel roundPanel(Color bg, int radius) {
        return new RoundedPanel(bg, radius);
    }

    private static final class RoundedPanel extends JPanel {
        private final Color bg; private final int radius;
        RoundedPanel(Color bg, int radius) { this.bg = bg; this.radius = radius; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
            g2.dispose(); super.paintComponent(g);
        }
    }

    static final class Item {
        final int id; final String label;
        Item(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    static void loadItems(JComboBox<Item> box, String sql, Object... p) throws SQLException {
        Item prev = (Item) box.getSelectedItem();
        box.removeAllItems();
        for (Object[] r : Db.rows(sql, p)) box.addItem(new Item(Db.i(r[0]), Db.s(r[1])));
        if (prev != null) select(box, prev.id);
    }

    static void select(JComboBox<Item> box, int id) {
        for (int i=0; i<box.getItemCount(); i++) if (box.getItemAt(i).id == id) { box.setSelectedIndex(i); return; }
    }

    static int selectedId(JComboBox<Item> box) {
        Item it = (Item) box.getSelectedItem();
        if (it == null) throw new IllegalArgumentException("Nothing to choose from yet. Add the required records first.");
        return it.id;
    }

    static String req(JTextComponent f, String label) {
        String s=f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException(label+" is required.");
        return s;
    }

    static int intIn(JTextComponent f, String label, int min, int max) {
        int v;
        try { v=Integer.parseInt(f.getText().trim()); } catch(NumberFormatException e) { throw new IllegalArgumentException(label+" must be a whole number."); }
        if(v<min || v>max) throw new IllegalArgumentException(label+" must be between "+min+" and "+max+".");
        return v;
    }

    static BigDecimal positive(JTextComponent f, String label) {
        BigDecimal v;
        try { v=new BigDecimal(f.getText().trim()); } catch(NumberFormatException e) { throw new IllegalArgumentException(label+" must be a number."); }
        if(v.signum()<=0) throw new IllegalArgumentException(label+" must be greater than 0.");
        return v;
    }

    static void checkPhoneEmail(String phone, String email) {
        if(!PHONE.matcher(phone).matches()) throw new IllegalArgumentException("Phone number must be 10 digits.");
        if(!EMAIL.matcher(email).matches()) throw new IllegalArgumentException("Invalid email address.");
    }

    static String money(BigDecimal v) { return String.format("Rs. %,d", v.setScale(0, RoundingMode.HALF_UP).longValue()); }
}
