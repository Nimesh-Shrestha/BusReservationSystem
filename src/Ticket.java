package ProjectIV;

import java.math.BigDecimal;

/** Everything printed on a ticket. */
final class Ticket {
    int id, userId, seatCount;
    String passenger, phone, busName, busNumber, busType, route, travelDate,
            fromStop, toStop, boardAt, alightAt, seats, status, bookedAt;
    BigDecimal total;

    String no() { return String.format("BR%06d", id); }
    static int parseNo(String no) { return Integer.parseInt(no.substring(2)); }
}
