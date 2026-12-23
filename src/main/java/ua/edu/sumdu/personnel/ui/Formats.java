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

    /** For example, 41 500,00. */
    static String money(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('\u00a0');
        symbols.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.00", symbols).format(value);
    }

    static String date(LocalDate value) {
        return DATE.format(value);
    }

    /** Accepts both a comma and a point, and spaces between groups of digits. */
    static BigDecimal parseNumber(String text, String field) {
        String number = text.replaceAll("[\\s\u00a0]", "").replace(',', '.');
        if (!number.matches("-?[0-9]{1,15}(\\.[0-9]{1,10})?")) {
            throw new ValidationException("Поле «" + field + "»: введіть число, наприклад 25000,50.");
        }
        return new BigDecimal(number);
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
