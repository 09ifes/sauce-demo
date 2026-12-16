package utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Exact decimal arithmetic for prices; floating point must never be used for money. */
public final class Money {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private Money() {
    }

    public static BigDecimal parse(String displayed) {
        return new BigDecimal(displayed.substring(displayed.indexOf('$') + 1).trim());
    }

    public static BigDecimal taxOn(BigDecimal amount) {
        return amount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
