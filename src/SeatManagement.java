package ProjectIV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Admin: see every seat of a schedule and block / unblock seats. Booked seats show who has them. */
final class SeatManagement extends JPanel implements Refreshable {
    private final JComboBox<UI.Item> schedules = new JComboBox<>();
    private final JPanel holder = new JPanel(new FlowLayout(FlowLayout.CENTER));
    private final JLabel note = new JLabel(" ");
    private boolean adjusting;

    SeatManagement() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(UI.BG);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        JButton refresh = UI.button("Refresh", UI.GRAY);
        refresh.addActionListener(e -> refresh());
        top.add(new JLabel("Schedule:")); top.add(schedules); top.add(refresh);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.heading("Seat Availability"), BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);
        north.add(SeatGrid.legend("Available", "Taken", "Blocked by admin"), BorderLayout.SOUTH);
        holder.setOpaque(false);
        note.setHorizontalAlignment(SwingConstants.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(holder), BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
        schedules.addActionListener(e -> { if (!adjusting) UI.safe(this, this::showSeats); });
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            adjusting = true;
            try {
                UI.loadItems(schedules, "SELECT s.schedule_id, CONCAT(s.travel_date,'  ',TIME_FORMAT(s.departure_time,'%H:%i'),'  ',"
                        + "b.bus_name,'  ',r.source,' to ',r.destination) FROM schedule s JOIN bus b ON b.bus_id=s.bus_id "
                        + "JOIN route r ON r.route_id=s.route_id WHERE s.travel_date>=CURDATE() "
                        + "ORDER BY s.travel_date, s.departure_time");
            } finally { adjusting = false; }
            showSeats();
        });
    }

    private void showSeats() throws Exception {
        holder.removeAll();
        if (schedules.getItemCount() == 0) {
            note.setText("No upcoming schedules.");
            holder.revalidate(); holder.repaint();
            return;
        }
        int sid = UI.selectedId(schedules);
        int total = Db.i(Db.scalar("SELECT b.total_seats FROM schedule s JOIN bus b ON b.bus_id=s.bus_id WHERE s.schedule_id=?", sid));
        Set<Integer> blocked = new HashSet<>();
        for (Object[] r : Db.rows("SELECT seat_no FROM seat_block WHERE schedule_id=?", sid)) blocked.add(Db.i(r[0]));
        Map<Integer, StringBuilder> booked = new HashMap<>();
        for (Object[] r : Db.rows("SELECT bs.seat_no, u.full_name, k.from_stop, k.to_stop FROM booking_seat bs "
                + "JOIN booking k ON k.booking_id=bs.booking_id JOIN users u ON u.user_id=k.user_id "
                + "WHERE k.schedule_id=? AND k.status='CONFIRMED' ORDER BY k.from_km", sid)) {
            StringBuilder sb = booked.computeIfAbsent(Db.i(r[0]), x -> new StringBuilder());
            if (sb.length() > 0) sb.append("; ");
            sb.append(Db.s(r[1])).append(" (").append(Db.s(r[2])).append(" to ").append(Db.s(r[3])).append(")");
        }
        SeatGrid grid = new SeatGrid(total, seat -> UI.safe(this, () -> toggle(sid, seat, booked, blocked)));
        for (int seat = 1; seat <= total; seat++) {
            if (booked.containsKey(seat)) grid.setState(seat, SeatGrid.State.BOOKED, "Booked: " + booked.get(seat));
            else if (blocked.contains(seat)) grid.setState(seat, SeatGrid.State.BLOCKED, "Blocked - click to unblock");
            else grid.setState(seat, SeatGrid.State.FREE, "Free - click to block");
        }
        holder.add(grid);
        note.setText(total + " seats  |  " + booked.size() + " with bookings  |  " + blocked.size() + " blocked");
        holder.revalidate(); holder.repaint();
    }

    private void toggle(int sid, int seat, Map<Integer, StringBuilder> booked, Set<Integer> blocked) throws Exception {
        if (booked.containsKey(seat)) {
            UI.info(this, "Seat " + seat + " has bookings:\n" + booked.get(seat).toString().replace("; ", "\n")
                    + "\n\nCancel the booking first if you need to block this seat.");
            return;
        }
        if (blocked.contains(seat)) Db.update("DELETE FROM seat_block WHERE schedule_id=? AND seat_no=?", sid, seat);
        else Db.update("INSERT INTO seat_block(schedule_id,seat_no) VALUES(?,?)", sid, seat);
        showSeats();
    }
}
