package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;

/** Passenger browse page: only routes with at least one active upcoming scheduled bus are shown. */
final class AvailableRoutesPanel extends JPanel implements Refreshable {
    private final JPanel cards = new JPanel();
    private final JLabel summary = UI.muted("Loading available routes...");

    AvailableRoutesPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(18, 20, 18, 20));
        setBackground(UI.BG);
        JPanel head = new JPanel(new BorderLayout(8, 4)); head.setOpaque(false);
        JLabel title = UI.heading("Available Routes");
        JLabel sub = UI.muted("Browse routes that currently have an active upcoming bus schedule.");
        head.add(title, BorderLayout.NORTH); head.add(sub, BorderLayout.CENTER);
        JButton refresh = UI.button("Refresh", UI.GRAY); refresh.addActionListener(e -> refresh());
        head.add(refresh, BorderLayout.EAST);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS)); cards.setBackground(UI.BG);
        add(head, BorderLayout.NORTH); add(UI.scroll(cards), BorderLayout.CENTER); add(summary, BorderLayout.SOUTH);
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            cards.removeAll();
            String sql = "SELECT r.route_id, r.source, r.destination, r.distance_km, r.duration_min, r.fixed_fare, " +
                    "COUNT(s.schedule_id) schedules, MIN(s.travel_date) next_date, " +
                    "MIN(s.departure_time) next_time " +
                    "FROM route r " +
                    "JOIN schedule s ON s.route_id=r.route_id " +
                    "JOIN bus b ON b.bus_id=s.bus_id " +
                    "JOIN route_stop fs ON fs.route_id=r.route_id AND TRIM(LOWER(fs.stop_name))=TRIM(LOWER(r.source)) " +
                    "JOIN route_stop ts ON ts.route_id=r.route_id AND TRIM(LOWER(ts.stop_name))=TRIM(LOWER(r.destination)) " +
                    "WHERE s.status='Active' AND b.status='Active' " +
                    "AND s.travel_date >= CURDATE() " +
                    "AND fs.distance_km < ts.distance_km " +
                    "AND (s.travel_date > CURDATE() OR s.departure_time >= CURTIME()) " +
                    "GROUP BY r.route_id,r.source,r.destination,r.distance_km,r.duration_min,r.fixed_fare " +
                    "ORDER BY next_date,next_time,r.source";
            int n = 0;
            for (Object[] r : Db.rows(sql)) { cards.add(card(r)); cards.add(Box.createVerticalStrut(10)); n++; }
            summary.setText(n + " route(s) currently available • Updated " + LocalDate.now());
            if (n == 0) {
                JPanel empty = UI.roundPanel(Color.WHITE, 18); empty.setLayout(new BorderLayout());
                empty.setBorder(new EmptyBorder(35, 25, 35, 25));
                JLabel e = new JLabel("No active upcoming routes are published yet.", SwingConstants.CENTER);
                e.setFont(UI.TITLE); e.setForeground(UI.PRIMARY); empty.add(e);
                cards.add(empty);
            }
            cards.revalidate(); cards.repaint();
        });
    }

    private JPanel card(Object[] r) {
        int routeId=Db.i(r[0]);
        JPanel p=UI.roundPanel(Color.WHITE,18);
        p.setBorder(new CompoundBorder(new LineBorder(UI.BORDER),new EmptyBorder(15,18,15,18)));
        p.setLayout(new BorderLayout(16,0)); p.setMaximumSize(new Dimension(Integer.MAX_VALUE,125));
        JPanel left=new JPanel(new BorderLayout(3,3)); left.setOpaque(false);
        JLabel route=new JLabel(esc(Db.s(r[1]))+"  →  "+esc(Db.s(r[2]))); route.setFont(UI.BOLD.deriveFont(18f)); route.setForeground(UI.PRIMARY);
        JLabel meta=new JLabel(Db.s(r[3])+" km  •  "+Db.i(r[4])+" min  •  "+Db.i(r[6])+" upcoming bus(es)"); meta.setForeground(UI.MUTED);
        left.add(route,BorderLayout.NORTH); left.add(meta,BorderLayout.CENTER);
        JLabel fare=new JLabel("From "+UI.money(Db.bd(r[5])),SwingConstants.RIGHT); fare.setFont(UI.BOLD.deriveFont(18f)); fare.setForeground(UI.PRIMARY);
        JLabel next=new JLabel("Next: "+Db.s(r[7])+"  "+Db.s(r[8]),SwingConstants.RIGHT); next.setForeground(UI.MUTED);
        JPanel right=new JPanel(new BorderLayout(3,3)); right.setOpaque(false); right.add(fare,BorderLayout.NORTH); right.add(next,BorderLayout.CENTER);
        JButton search=new JButton("Search this route  →"); search.setFont(UI.BOLD); search.addActionListener(e -> openSearch(routeId));
        right.add(search,BorderLayout.SOUTH);
        p.add(left,BorderLayout.CENTER); p.add(right,BorderLayout.EAST); return p;
    }
    private void openSearch(int routeId) {
        Window w=SwingUtilities.getWindowAncestor(this);
        if(w instanceof PassengerDashboard pd) pd.searchRoute(routeId);
    }
    private static String esc(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
