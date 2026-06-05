package com.spring.JavaT.common.validation;

/** Phone defaults and patterns for Rwanda (+250). */
public final class PhoneConstants {

    public static final String DEFAULT_COUNTRY_CODE = "+250";

    /** Rwanda mobile: 9 digits starting with 7 (e.g. 788123456). */
    public static final String RWANDA_LOCAL_PATTERN = "^7\\d{8}$";

    /** International country code e.g. +250, +1, +44. */
    public static final String COUNTRY_CODE_PATTERN = "^\\+[1-9]\\d{0,3}$";

    private PhoneConstants() {}
}
