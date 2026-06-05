package com.spring.JavaT.common.validation;

/** Rwanda national ID — exactly 16 digits. */
public final class NationalIdConstants {

    public static final String PATTERN = "^\\d{16}$";

    public static final String INVALID_MESSAGE =
            "National ID must be exactly 16 digits (e.g. 1199880012345678)";

    private NationalIdConstants() {}
}
