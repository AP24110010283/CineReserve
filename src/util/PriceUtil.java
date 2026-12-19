package util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility for Indian Rupee (₹) price formatting and ticket computations.
 */
public class PriceUtil {

    public static String formatPrice(double amount) {
        return String.format("₹%.2f", amount);
    }

    public static String formatRupees(double amount) {
        return "₹" + Math.round(amount);
    }
}

