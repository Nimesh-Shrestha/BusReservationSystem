package ProjectIV;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One search result: a scheduled bus that serves the passenger's boarding and destination stops. */
record Trip(int scheduleId, String busName, String busNumber, String busType, int totalSeats,
            String route, String date, String fromStop, String toStop,
            BigDecimal fromKm, BigDecimal toKm, LocalDateTime boardAt, LocalDateTime alightAt,
            BigDecimal farePerSeat, int seatsLeft) {}
