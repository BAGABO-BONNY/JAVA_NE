package com.spring.JavaT.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/** Validates Rwanda national ID: exactly 16 numeric digits. */
public class ValidNationalIdValidator implements ConstraintValidator<ValidNationalId, String> {

    private static final Pattern NATIONAL_ID = Pattern.compile(NationalIdConstants.PATTERN);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return NATIONAL_ID.matcher(NationalIdValidation.normalize(value)).matches();
    }
}
