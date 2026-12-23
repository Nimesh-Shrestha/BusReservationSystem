package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/** Passenger application shell with app-like sidebar navigation and a focused booking experience. */
public class PassengerDashboard extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final SearchPanel search = new SearchPanel();
    private final AvailableRoutesPanel routes = new AvailableRoutesPanel();
    private final MyBookingsPanel bookings = new MyBookingsPanel();
    private final ProfilePanel profile = new ProfilePanel();

    public PassengerDashboard() {
        setTitle("BusGo - Passenger");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UI.PRIMARY);
        sidebar.setBorder(new EmptyBorder(22, 14, 18, 14));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel logo = new JLabel("<html><span style='font-size:24px'>🚌</span> <b>BUSGO</b></html>");
        logo.setForeground(Color.WHITE); logo.setFont(UI.TITLE);
        JLabel tag = new JLabel("Smart bus reservation");
        tag.setForeground(new Color(0x9FB6CE)); tag.setFont(UI.SMALL);
        sidebar.add(logo); sidebar.add(Box.createVerticalStrut(3)); sidebar.add(tag);
        sidebar.add(Box.createVerticalStrut(28));

        JButton home = UI.navButton("⌂", "Find a Bus");
        JButton trips = UI.navButton("▣", "My Trips");
        JButton routeBtn = UI.navButton("⌁", "Available Routes");
        JButton account = UI.navButton("◉", "My Profile");
        JButton[] nav = {home,trips,routeBtn,account};
        for (JButton b : nav) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            sidebar.add(b); sidebar.add(Box.createVerticalStrut(5));
        }

        sidebar.add(Box.createVerticalGlue());
        JPanel user = UI.roundPanel(new Color(0x173552), 16);
        user.setLayout(new BorderLayout(8, 2));
        user.setBorder(new EmptyBorder(10, 11, 10, 11));
        JLabel who = new JLabel("<html><b>" + esc(Session.fullName) + "</b><br><span style='color:#9FB6CE'>Passenger account</span></html>");
        who.setForeground(Color.WHITE);
        user.add(who, BorderLayout.CENTER);
        sidebar.add(user);
        sidebar.add(Box.createVerticalStrut(10));

        JButton logout = UI.navButton("↪", "Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        sidebar.add(logout);

        content.setBackground(UI.BG);
        content.add(search, "home");
        content.add(routes, "routes");
        content.add(bookings, "trips");
        content.add(profile, "profile");

        home.addActionListener(e -> show("home", search));
        routeBtn.addActionListener(e -> show("routes", routes));
        trips.addActionListener(e -> show("trips", bookings));
        account.addActionListener(e -> show("profile", profile));
        logout.addActionListener(e -> {
            Session.clear(); dispose(); new LoginUI().setVisible(true);
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,UI.BORDER), new EmptyBorder(12,20,12,20)));
        JLabel title = new JLabel("Your journey starts here");
        title.setFont(UI.BOLD.deriveFont(18f)); title.setForeground(UI.PRIMARY);
        JLabel date = new JLabel(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")));
        date.setForeground(UI.MUTED);
        top.add(title, BorderLayout.WEST); top.add(date, BorderLayout.EAST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UI.BG);
        main.add(top, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
        SwingUtilities.invokeLater(search::refresh);
    }

    void searchRoute(int routeId) {
        show("home", search);
        UI.safe(search, () -> search.searchRoute(routeId));
    }

    private void show(String name, Refreshable r) {
        cards.show(content, name);
        r.refresh();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
