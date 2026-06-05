package com.spring.JavaT.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates {@code countryCode} and {@code phoneNumber} fields on the same DTO.
 * Rwanda (+250) is the default; local numbers must be 9 digits starting with 7.
 */
@Documented
@Constraint(validatedBy = ValidPhoneFieldsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhoneFields {

    String message() default ValidationMessages.PHONE_INVALID;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** Whether phone fields are required (true for registration/create). */
    boolean required() default true;
}
