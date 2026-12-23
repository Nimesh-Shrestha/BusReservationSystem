package ProjectIV;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Trip search, seat availability, booking and cancellation.
 *
 * Because passengers may ride only part of a route, a seat is "taken" for a new passenger only when an existing
 * confirmed booking overlaps the requested segment:   existing.from < new.to  AND  existing.to > new.from.
 * A seat freed at Mugling can therefore be sold again to someone boarding at Mugling.
 */
final class BookingService {
    private BookingService() {}

    static final int MAX_SEATS = 6;
    static final int CANCEL_CUTOFF_MIN = 60;

    static LocalDateTime dt(String s) { return LocalDateTime.parse(s.substring(0, 19).replace(' ', 'T')); }

    /**
     * Finds active scheduled buses serving the requested segment.
     *
     * Important: a route is searchable only when both requested stops exist on
     * that route and are in the correct order.  The query trims/case-folds stop
     * names so old data containing accidental spaces does not make a valid bus
     * disappear.
     */
    static List<Trip> search(String from, String to, LocalDate date) throws SQLException {
        return search(from, to, date, null);
    }

    /** Same search, optionally restricted to one route (used by Available Routes). */
    static List<Trip> search(String from, String to, LocalDate date, Integer routeId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT s.schedule_id, b.bus_name, b.bus_number, b.bus_type, b.total_seats, " +
                "r.source, r.destination, r.distance_km, r.fixed_fare, s.travel_date, s.departure_time, " +
                "fs.stop_name, fs.distance_km, fs.minutes_from_start, ts.stop_name, ts.distance_km, ts.minutes_from_start " +
                "FROM schedule s " +
                "JOIN bus b ON b.bus_id=s.bus_id " +
                "JOIN route r ON r.route_id=s.route_id " +
                "JOIN route_stop fs ON fs.route_id=r.route_id AND TRIM(LOWER(fs.stop_name))=TRIM(LOWER(?)) " +
                "JOIN route_stop ts ON ts.route_id=r.route_id AND TRIM(LOWER(ts.stop_name))=TRIM(LOWER(?)) " +
                "WHERE s.travel_date=? AND s.status='Active' AND b.status='Active' " +
                "AND fs.distance_km < ts.distance_km ");
        List<Object> params = new ArrayList<>();
        params.add(from.trim());
        params.add(to.trim());
        params.add(date);
        if (routeId != null) {
            sql.append("AND r.route_id=? ");
            params.add(routeId);
        }
        sql.append("ORDER BY s.departure_time, b.bus_name");

        List<Trip> out = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Object[] r : Db.rows(sql.toString(), params.toArray())) {
            LocalDate travelDate = LocalDate.parse(Db.s(r[9]));
            LocalTime departure = LocalTime.parse(Db.s(r[10]));
            LocalDateTime start = LocalDateTime.of(travelDate, departure);
            LocalDateTime board = start.plusMinutes(Db.i(r[13]));
            LocalDateTime alight = start.plusMinutes(Db.i(r[16]));

            // Only reject a trip when the passenger's boarding time has actually
            // passed.  Future travel dates must never be filtered by the current
            // clock time.
            if (!board.isAfter(now)) continue;

            BigDecimal routeKm = Db.bd(r[7]);
            BigDecimal fixed = Db.bd(r[8]);
            BigDecimal fromKm = Db.bd(r[12]);
            BigDecimal toKm = Db.bd(r[15]);
            int id = Db.i(r[0]);
            int total = Db.i(r[4]);
            int left = total - unavailableSeats(id, fromKm, toKm).size();

            out.add(new Trip(id, Db.s(r[1]), Db.s(r[2]), Db.s(r[3]), total,
                    Db.s(r[5]) + " to " + Db.s(r[6]), Db.s(r[9]), Db.s(r[11]), Db.s(r[14]),
                    fromKm, toKm, board, alight, FareCalc.fare(fixed, routeKm, fromKm, toKm), left));
        }
        return out;
    }

    /** Seats that cannot be sold for the segment fromKm..toKm (blocked by admin or booked on an overlapping segment). */
    static Set<Integer> unavailableSeats(Connection c, int scheduleId, BigDecimal fromKm, BigDecimal toKm) throws SQLException {
        Set<Integer> set = new TreeSet<>();
        for (Object[] r : Db.rows(c, "SELECT seat_no FROM seat_block WHERE schedule_id=?", scheduleId)) set.add(Db.i(r[0]));
        for (Object[] r : Db.rows(c, "SELECT bs.seat_no FROM booking_seat bs JOIN booking b ON b.booking_id=bs.booking_id "
                + "WHERE b.schedule_id=? AND b.status='CONFIRMED' AND b.from_km < ? AND b.to_km > ?", scheduleId, toKm, fromKm))
            set.add(Db.i(r[0]));
        return set;
    }

    static Set<Integer> unavailableSeats(int scheduleId, BigDecimal fromKm, BigDecimal toKm) throws SQLException {
        try (Connection c = DBConnection.getConnection()) { return unavailableSeats(c, scheduleId, fromKm, toKm); }
    }

    /** Books the seats atomically. The schedule row is locked so two people can't take the same seat. Returns booking id. */
    static int book(int userId, Trip t, List<Integer> seats) throws Exception {
        if (seats.isEmpty()) throw new IllegalArgumentException("Select at least one seat.");
        if (seats.size() > MAX_SEATS) throw new IllegalArgumentException("You can book at most " + MAX_SEATS + " seats at once.");
        if (t.boardAt().isBefore(LocalDateTime.now()))
            throw new IllegalStateException("This bus has already left your boarding stop.");
        int[] result = new int[1];
        Db.tx(c -> {
            List<Object[]> s = Db.rows(c, "SELECT s.status, b.total_seats FROM schedule s JOIN bus b ON b.bus_id=s.bus_id "
                    + "WHERE s.schedule_id=? FOR UPDATE", t.scheduleId());
            if (s.isEmpty() || !"Active".equals(Db.s(s.get(0)[0])))
                throw new IllegalStateException("This schedule is no longer available.");
            int total = Db.i(s.get(0)[1]);
            Set<Integer> taken = unavailableSeats(c, t.scheduleId(), t.fromKm(), t.toKm());
            for (int seat : seats) {
                if (seat < 1 || seat > total) throw new IllegalArgumentException("Invalid seat number " + seat + ".");
                if (taken.contains(seat))
                    throw new IllegalStateException("Seat " + seat + " was just taken by another passenger. Please pick different seats.");
            }
            BigDecimal totalFare = t.farePerSeat().multiply(BigDecimal.valueOf(seats.size()));
            long id = Db.insert(c, "INSERT INTO booking(user_id,schedule_id,from_stop,to_stop,from_km,to_km,board_at,alight_at,seat_count,total_fare) "
                            + "VALUES(?,?,?,?,?,?,?,?,?,?)", userId, t.scheduleId(), t.fromStop(), t.toStop(),
                    t.fromKm(), t.toKm(), t.boardAt(), t.alightAt(), seats.size(), totalFare);
            for (int seat : seats) Db.update(c, "INSERT INTO booking_seat(booking_id,seat_no) VALUES(?,?)", id, seat);
            result[0] = (int) id;
        });
        return result[0];
    }

    /** userId = 0 means an administrator (no ownership / time-limit checks). */
    static void cancel(int bookingId, int userId) throws SQLException {
        List<Object[]> r = Db.rows("SELECT status, user_id, board_at FROM booking WHERE booking_id=?", bookingId);
        if (r.isEmpty()) throw new IllegalArgumentException("Booking not found.");
        Object[] b = r.get(0);
        if (userId != 0 && Db.i(b[1]) != userId) throw new IllegalArgumentException("This booking belongs to another user.");
        if (!"CONFIRMED".equals(Db.s(b[0]))) throw new IllegalStateException("This booking is already cancelled.");
        if (userId != 0 && LocalDateTime.now().plusMinutes(CANCEL_CUTOFF_MIN).isAfter(dt(Db.s(b[2]))))
            throw new IllegalStateException("Bookings can only be cancelled at least " + CANCEL_CUTOFF_MIN + " minutes before boarding.");
        Db.update("UPDATE booking SET status='CANCELLED', cancelled_at=? WHERE booking_id=? AND status='CONFIRMED'",
                LocalDateTime.now(), bookingId);
    }

    static Ticket getTicket(int bookingId, int userId) throws SQLException {
        List<Object[]> rows = Db.rows("SELECT b.booking_id, b.user_id, u.full_name, u.phone, bus.bus_name, bus.bus_number, bus.bus_type, "
                + "r.source, r.destination, s.travel_date, b.from_stop, b.to_stop, b.board_at, b.alight_at, "
                + "(SELECT GROUP_CONCAT(seat_no ORDER BY seat_no SEPARATOR ', ') FROM booking_seat WHERE booking_id=b.booking_id), "
                + "b.seat_count, b.total_fare, b.status, b.booked_at "
                + "FROM booking b JOIN users u ON u.user_id=b.user_id JOIN schedule s ON s.schedule_id=b.schedule_id "
                + "JOIN bus ON bus.bus_id=s.bus_id JOIN route r ON r.route_id=s.route_id WHERE b.booking_id=?", bookingId);
        if (rows.isEmpty()) throw new IllegalArgumentException("Booking not found.");
        Object[] r = rows.get(0);
        if (userId != 0 && Db.i(r[1]) != userId) throw new IllegalArgumentException("This booking belongs to another user.");
        Ticket t = new Ticket();
        t.id = Db.i(r[0]); t.userId = Db.i(r[1]); t.passenger = Db.s(r[2]); t.phone = Db.s(r[3]);
        t.busName = Db.s(r[4]); t.busNumber = Db.s(r[5]); t.busType = Db.s(r[6]);
        t.route = Db.s(r[7]) + " to " + Db.s(r[8]); t.travelDate = Db.s(r[9]);
        t.fromStop = Db.s(r[10]); t.toStop = Db.s(r[11]);
        t.boardAt = Db.s(r[12]).substring(0, 16); t.alightAt = Db.s(r[13]).substring(0, 16);
        t.seats = Db.s(r[14]); t.seatCount = Db.i(r[15]); t.total = Db.bd(r[16]);
        t.status = Db.s(r[17]); t.bookedAt = Db.s(r[18]).substring(0, 16);
        return t;
    }
}
