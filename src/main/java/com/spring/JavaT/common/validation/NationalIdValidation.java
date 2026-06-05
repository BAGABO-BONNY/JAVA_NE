package com.spring.JavaT.common.validation;

/** Normalizes and validates Rwanda national IDs. */
public final class NationalIdValidation {

    private NationalIdValidation() {}

    /** Strips whitespace; national ID must be 16 digits after normalization. */
    public static String normalize(String nationalId) {
        if (nationalId == null) {
            return null;
        }
        return nationalId.strip().replaceAll("\\s+", "");
    }
}
