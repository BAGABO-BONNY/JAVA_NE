package com.spring.JavaT.common.validation;

import java.util.regex.Pattern;

/** Validates and normalizes country code + local phone number pairs. */
public final class PhoneValidation {

    private static final Pattern COUNTRY_CODE = Pattern.compile(PhoneConstants.COUNTRY_CODE_PATTERN);
    private static final Pattern RWANDA_LOCAL = Pattern.compile(PhoneConstants.RWANDA_LOCAL_PATTERN);
    private static final Pattern GENERIC_LOCAL = Pattern.compile("^[0-9]{6,14}$");

    private PhoneValidation() {}

    public static String defaultCountryCode(String countryCode) {
        return requireRwandaCountryCode(countryCode);
    }

    /**
     * Returns {@code +250}. Rejects any other country code when explicitly provided.
     */
    public static String requireRwandaCountryCode(String countryCode) {
        if (countryCode != null && !countryCode.isBlank()
                && !PhoneConstants.DEFAULT_COUNTRY_CODE.equals(countryCode.strip())) {
            throw new IllegalArgumentException(ValidationMessages.COUNTRY_CODE_INVALID);
        }
        return PhoneConstants.DEFAULT_COUNTRY_CODE;
    }

    public static boolean isRwandaCountryCode(String countryCode) {
        if (countryCode == null || countryCode.isBlank()) {
            return true;
        }
        return PhoneConstants.DEFAULT_COUNTRY_CODE.equals(countryCode.strip());
    }

    /** Strips spaces and leading 0 from local numbers (0788… → 788…). */
    public static String normalizeLocal(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }
        String normalized = phoneNumber.strip().replaceAll("\\s+", "");
        if (normalized.startsWith("0") && normalized.length() > 1) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }

    public static boolean isValidCountryCode(String countryCode) {
        return countryCode != null && COUNTRY_CODE.matcher(countryCode.strip()).matches();
    }

    public static boolean isValidLocalNumber(String countryCode, String localNumber) {
        if (localNumber == null || localNumber.isBlank()) {
            return false;
        }
        String local = normalizeLocal(localNumber);
        if (PhoneConstants.DEFAULT_COUNTRY_CODE.equals(defaultCountryCode(countryCode))) {
            return RWANDA_LOCAL.matcher(local).matches();
        }
        return GENERIC_LOCAL.matcher(local).matches();
    }

    public static String formatFull(String countryCode, String localNumber) {
        return defaultCountryCode(countryCode) + normalizeLocal(localNumber);
    }

    public static String validationMessage(String countryCode) {
        if (PhoneConstants.DEFAULT_COUNTRY_CODE.equals(defaultCountryCode(countryCode))) {
            return "Rwanda phone number must be 9 digits starting with 7 (e.g. 788123456). "
                    + "Country code defaults to +250.";
        }
        return "Phone number must be 6–14 digits for the selected country code.";
    }
}
