package com.zenith.indicators;

import com.zenith.data.PriceBar;
import java.util.List;

/**
 * Puts a price recorded in the past on the same scale as today's price series.
 *
 * <p>A ruling keeps the close the committee saw, but providers rewrite their history after a stock split: Sandisk's
 * $1,371 close of 19 Oct 2026 became $171 once it split 8 for 1. Comparing the two makes a split look like a crash.
 */
public final class Splits {

    /**
     * How far the recorded and the current figure for the same day may differ before it is a split. Dividend
     * adjustments move past closes by a few percent at most; the smallest usual split (5 for 4) moves them by 20%.
     */
    private static final double TOLERANCE = 0.10;

    private Splits() {}

    /**
     * What to multiply a price recorded on {@code asOf} by: 0.125 after an 8-for-1 split, 1 when there was none or
     * the series doesn't reach back that far.
     */
    public static double factor(double recordedClose, String asOf, List<PriceBar> bars) {
        if (recordedClose <= 0) return 1;
        return bars.stream().filter(b -> b.date().equals(asOf)).findFirst()
                .map(b -> b.close() / recordedClose)
                .filter(f -> f > 0 && (f < 1 - TOLERANCE || f > 1 / (1 - TOLERANCE)))
                .orElse(1.0);
    }
}
