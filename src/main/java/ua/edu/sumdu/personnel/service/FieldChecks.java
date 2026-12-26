package ua.edu.sumdu.personnel.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Checks shared by the validators.
 */
final class FieldChecks {
    /** The largest value that fits into NUMERIC(10, 2). */
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999.99");

    private FieldChecks() {
    }

    static void checkRequired(List<String> errors, String field, String value, int maxLength) {
        if (value == null || value.isBlank()) {
            errors.add(field + " is required.");
        } else {
            checkLength(errors, field, value, maxLength);
        }
    }

    static void checkLength(List<String> errors, String field, String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            errors.add(field + ": at most " + maxLength + " characters.");
        }
    }

    static void checkMoney(List<String> errors, String field, BigDecimal value) {
        if (value == null) {
            errors.add(field + " is required.");
        } else if (value.signum() < 0 || value.compareTo(MAX_MONEY) > 0) {
            errors.add(field + ": a value from 0 to " + MAX_MONEY.toPlainString() + ".");
        } else if (value.stripTrailingZeros().scale() > 2) {
            errors.add(field + ": at most two decimal places.");
        }
    }
}
