package ua.edu.sumdu.personnel.ui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import javafx.util.StringConverter;
import ua.edu.sumdu.personnel.exception.ValidationException;

/**
 * Conversion between values and the text shown to the user.
 */
final class Formats {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Formats() {
    }

    /** For example, 41,500.00. */
    static String money(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        return new DecimalFormat("#,##0.00", symbols).format(value);
    }

    static String date(LocalDate value) {
        return DATE.format(value);
    }

    /** Accepts a decimal point, and commas or spaces between groups of three digits. */
    static BigDecimal parseNumber(String text, String field) {
        String number = text.strip();
        if (!number.matches("-?([0-9]{1,15}|[0-9]{1,3}([, ][0-9]{3}){1,4})(\\.[0-9]{1,10})?")) {
            throw new ValidationException(field + ": enter a number, for example 25000.50.");
        }
        return new BigDecimal(number.replaceAll("[, ]", ""));
    }

    /** Trims the text; an empty text becomes {@code null}. */
    static String optionalText(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }

    /** Converter for a date picker; wrong text gives {@code null}. */
    static StringConverter<LocalDate> dateConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate value) {
                return value == null ? "" : date(value);
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return text == null || text.isBlank() ? null : LocalDate.parse(text.strip(), DATE);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }
}
