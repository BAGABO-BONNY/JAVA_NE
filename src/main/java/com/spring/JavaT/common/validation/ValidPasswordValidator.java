package com.spring.JavaT.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Password rules: 8–72 characters, uppercase, lowercase, digit, and special character.
 */
public class ValidPasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 72;

    private static final Pattern HAS_UPPERCASE    = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE    = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT        = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL_CHAR = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) {
            return true;
        }

        List<String> failures = new ArrayList<>();
        if (password.length() < MIN_LENGTH) {
            failures.add("at least 8 characters");
        }
        if (password.length() > MAX_LENGTH) {
            failures.add("no more than 72 characters");
        }
        if (!HAS_UPPERCASE.matcher(password).find()) {
            failures.add("one uppercase letter (A–Z)");
        }
        if (!HAS_LOWERCASE.matcher(password).find()) {
            failures.add("one lowercase letter (a–z)");
        }
        if (!HAS_DIGIT.matcher(password).find()) {
            failures.add("one digit (0–9)");
        }
        if (!HAS_SPECIAL_CHAR.matcher(password).find()) {
            failures.add("one special character (!@#$%^&*…)");
        }

        if (failures.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Password must contain " + String.join(", ", failures)
        ).addConstraintViolation();
        return false;
    }
}
