package com.company.project.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Technical helper utility providing static methods for string manipulation,
 * sensitive data masking, slug generation, and validation checks.
 * Contains purely technical methods without any business logic.
 */
public final class StringUtil {

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    private StringUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static boolean isEmpty(CharSequence cs) {
        return cs == null || cs.length() == 0;
    }

    public static boolean isNotEmpty(CharSequence cs) {
        return !isEmpty(cs);
    }

    public static boolean isBlank(CharSequence cs) {
        if (cs == null) {
            return true;
        }
        for (int i = 0; i < cs.length(); i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNotBlank(CharSequence cs) {
        return !isBlank(cs);
    }

    /**
     * Masks sensitive string content, keeping a prefix and suffix visible.
     * Example: maskSensitive("mysecrettoken123", 3, 3) -> "mys**********123"
     */
    public static String maskSensitive(String input, int startVisible, int endVisible) {
        if (input == null) {
            return null;
        }
        int len = input.length();
        if (len <= (startVisible + endVisible)) {
            return "*".repeat(len);
        }
        String prefix = input.substring(0, startVisible);
        String suffix = input.substring(len - endVisible);
        String masked = "*".repeat(len - startVisible - endVisible);
        return prefix + masked + suffix;
    }

    /**
     * Converts a string to an SEO-friendly URL slug (handling Vietnamese diacritics).
     */
    public static String toSlug(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        String nowhitespace = WHITESPACE.matcher(input.trim()).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(normalized).replaceAll("");
        slug = slug.replace('đ', 'd').replace('Đ', 'D');
        slug = NON_LATIN.matcher(slug).replaceAll("");
        slug = slug.replaceAll("-{2,}", "-");
        slug = slug.replaceAll("^-|-$", "");
        return slug.toLowerCase(Locale.ENGLISH);
    }
}
