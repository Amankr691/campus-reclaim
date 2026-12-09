package com.campus.lostfound.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Server-side input validation and campus lookup constants.
 */
public final class Validator {

    public static final List<String> CATEGORIES = List.of(
            "Electronics", "Books", "ID Card", "Keys",
            "Wallet", "Clothing", "Bags", "Accessories", "Other"
    );

    public static final List<String> LOCATIONS = List.of(
            "Library", "Canteen", "Main Gate", "Block A", "Block B", "Block C",
            "Hostel", "Sports Ground", "Parking", "Auditorium", "Lab Complex", "Admin Block"
    );

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{7,15}$");
    private static final Pattern ROLL_NO_PATTERN =
            Pattern.compile("^[A-Za-z0-9\\-]{3,30}$");

    private Validator() {}

    public static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    public static String trimOrEmpty(String val) {
        return val == null ? "" : val.trim();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidRollNo(String rollNo) {
        return !isBlank(rollNo) && ROLL_NO_PATTERN.matcher(rollNo.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 64;
    }

    public static boolean isValidCategory(String category) {
        return category != null && CATEGORIES.contains(category);
    }

    public static boolean isValidLocation(String location) {
        return location != null && LOCATIONS.contains(location);
    }

    public static Date parseDate(String dateStr) {
        if (isBlank(dateStr)) {
            return null;
        }
        try {
            LocalDate localDate = LocalDate.parse(dateStr.trim());
            if (localDate.isAfter(LocalDate.now())) {
                return null;
            }
            return Date.valueOf(localDate);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static Integer parsePositiveInt(String val) {
        if (isBlank(val)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(val.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
