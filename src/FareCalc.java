package ProjectIV;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Fixed-fare-per-route pricing.
 * Each route has ONE fixed fare for its full length. A passenger who boards at one stop and gets off at another
 * pays the share of that fare that matches the distance travelled:
 *
 *     fare = fixedFare x (toKm - fromKm) / routeLengthKm      (rounded to the nearest rupee)
 */
final class FareCalc {
    private FareCalc() {}

    static BigDecimal fare(BigDecimal fixedFare, BigDecimal routeKm, BigDecimal fromKm, BigDecimal toKm) {
        if (toKm.compareTo(fromKm) <= 0)
            throw new IllegalArgumentException("The destination stop must come after the boarding stop.");
        BigDecimal f = fixedFare.multiply(toKm.subtract(fromKm)).divide(routeKm, 0, RoundingMode.HALF_UP);
        return f.max(BigDecimal.ONE);
    }
}
