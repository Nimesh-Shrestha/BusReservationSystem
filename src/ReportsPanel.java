package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Admin dashboard with operational KPIs, revenue summary and system health indicators. */
final class ReportsPanel extends JPanel implements Refreshable {
    private final JPanel cards = new JPanel(new GridLayout(2,4,12,12));
    private final DefaultTableModel model = UI.model("Route","Confirmed bookings","Seats sold","Revenue");
    private final JLabel status = new JLabel(" ");

    ReportsPanel() {
        setLayout(new BorderLayout(14,14));
        setBorder(new EmptyBorder(18,20,18,20));
        setBackground(UI.BG);

        JPanel header=new JPanel(new BorderLayout(8,0)); header.setOpaque(false);
        JPanel h=new JPanel(new BorderLayout(3,3)); h.setOpaque(false);
        h.add(UI.heading("Operations Dashboard"),BorderLayout.NORTH);
        h.add(UI.muted("Monitor buses, schedules, bookings and route revenue from one place."),BorderLayout.CENTER);
        JButton refresh=UI.button("↻ Refresh",UI.ACCENT);
        refresh.addActionListener(e->refresh());
        header.add(h,BorderLayout.WEST); header.add(refresh,BorderLayout.EAST);

        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 175));

        JPanel tableBox=UI.surface(); tableBox.setLayout(new BorderLayout(0,10));
        JPanel th=new JPanel(new BorderLayout()); th.setOpaque(false);
        th.add(UI.subheading("Revenue by route"),BorderLayout.WEST);
        JLabel note=UI.muted("Confirmed bookings only"); th.add(note,BorderLayout.EAST);
        tableBox.add(th,BorderLayout.NORTH);
        tableBox.add(UI.scroll(UI.table(model)),BorderLayout.CENTER);

        status.setBorder(new EmptyBorder(5,2,0,2)); status.setForeground(UI.MUTED);
        JPanel bottom=new JPanel(new BorderLayout()); bottom.setOpaque(false);
        bottom.add(status,BorderLayout.WEST);
        bottom.add(UI.muted("Tip: use Schedules → Seat Availability to inspect segment-level occupancy."),BorderLayout.EAST);

        JPanel body=new JPanel(new BorderLayout(0,12)); body.setOpaque(false);
        body.add(cards,BorderLayout.NORTH);
        body.add(tableBox,BorderLayout.CENTER);
        add(header,BorderLayout.NORTH);
        add(body,BorderLayout.CENTER);
        add(bottom,BorderLayout.SOUTH);
    }

    private static String count(String sql)throws Exception{return String.valueOf(Db.num(Db.scalar(sql)));}

    @Override public void refresh(){
        UI.safe(this,()->{
            cards.removeAll();
            cards.add(UI.card("TOTAL BUSES",count("SELECT COUNT(*) FROM bus"),UI.PRIMARY_2));
            cards.add(UI.card("ACTIVE ROUTES",count("SELECT COUNT(*) FROM route"),UI.ACCENT_DARK));
            cards.add(UI.card("UPCOMING TRIPS",count("SELECT COUNT(*) FROM schedule WHERE travel_date>=CURDATE() AND status='Active'"),new Color(0x6D4BC3)));
            cards.add(UI.card("PASSENGERS",count("SELECT COUNT(*) FROM users"),new Color(0xD97706)));
            cards.add(UI.card("CONFIRMED",count("SELECT COUNT(*) FROM booking WHERE status='CONFIRMED'"),UI.OK));
            cards.add(UI.card("CANCELLED",count("SELECT COUNT(*) FROM booking WHERE status='CANCELLED'"),UI.DANGER));
            cards.add(UI.card("SEATS SOLD",count("SELECT COALESCE(SUM(seat_count),0) FROM booking WHERE status='CONFIRMED'"),new Color(0x475569)));
            cards.add(UI.card("REVENUE",UI.money(Db.bd(Db.scalar("SELECT COALESCE(SUM(total_fare),0) FROM booking WHERE status='CONFIRMED'"))),UI.PRIMARY));
            cards.revalidate(); cards.repaint();

            model.setRowCount(0);
            for(Object[] r:Db.rows("SELECT CONCAT(r.source,' to ',r.destination),COUNT(b.booking_id),COALESCE(SUM(b.seat_count),0),"
                    +"COALESCE(SUM(b.total_fare),0) FROM route r LEFT JOIN schedule s ON s.route_id=r.route_id "
                    +"LEFT JOIN booking b ON b.schedule_id=s.schedule_id AND b.status='CONFIRMED' "
                    +"GROUP BY r.route_id,r.source,r.destination ORDER BY 4 DESC")){
                r[3]=UI.money(Db.bd(r[3])); model.addRow(r);
            }
            status.setText("Last refreshed: "+java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
        });
    }
}
