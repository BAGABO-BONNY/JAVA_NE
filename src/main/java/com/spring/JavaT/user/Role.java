package com.spring.JavaT.user;

/**
 * Utility Billing System roles.
 *
 * <p>Spring Security expects {@code ROLE_} prefix in {@link User#getAuthorities()}.
 */
public enum Role {

    /** Configure tariffs, approve bills, manage users. */
    ADMIN,

    /** Capture meter readings. */
    OPERATOR,

    /** Approve bills and payments. */
    FINANCE,

    /** View bills and payment history. */
    CUSTOMER
}
