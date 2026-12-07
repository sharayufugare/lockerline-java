package com.lockerline.parcel;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Formatting and parsing external parcel identifiers such as P001. */
public final class ParcelIds {

    private static final Pattern FORMAT = Pattern.compile("^P(\\d{3,})$");

    private ParcelIds() {}

    /** Renders a database id as P001 (three digits minimum, wider when needed). */
    public static String format(long id) {
        return String.format("P%03d", id);
    }

    /** Parses P001 back to 1, or empty when the string is not a valid parcel id. */
    public static Optional<Long> parse(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        Matcher matcher = FORMAT.matcher(raw);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            long id = Long.parseLong(matcher.group(1));
            return id > 0 ? Optional.of(id) : Optional.empty();
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }
}