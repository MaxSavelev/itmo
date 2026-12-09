package lab3;

import java.io.Serializable;
import java.math.BigDecimal;

public final class CheckResult implements Serializable {
    private final String x;
    private final String y;
    private final int r;
    private final boolean hit;

    CheckResult(BigDecimal x, BigDecimal y, int r, boolean hit) {
        this.x = x.toPlainString();
        this.y = y.toPlainString();
        this.r = r;
        this.hit = hit;
    }

    public String getX() {
        return x;
    }

    public String getY() {
        return y;
    }

    public int getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }
}
