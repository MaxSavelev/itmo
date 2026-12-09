package lab3;

import java.math.BigDecimal;

final class Area {
    private Area() {
    }

    static boolean contains(BigDecimal x, BigDecimal y, int radius) {
        BigDecimal r = BigDecimal.valueOf(radius);
        BigDecimal halfRadius = r.divide(BigDecimal.valueOf(2));

        boolean inTriangle = x.signum() >= 0 && y.signum() >= 0
                && x.add(y).compareTo(halfRadius) <= 0;
        boolean inQuarterCircle = x.signum() <= 0 && y.signum() <= 0
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;
        boolean inRectangle = x.signum() >= 0 && x.compareTo(r) <= 0
                && y.signum() <= 0 && y.compareTo(halfRadius.negate()) >= 0;

        return inTriangle || inQuarterCircle || inRectangle;
    }
}
