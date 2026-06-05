package com.spring.JavaT.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Method;
import java.math.BigDecimal;

public class ValidMeterReadingValidator implements ConstraintValidator<ValidMeterReading, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        BigDecimal previous = invokeDecimalGetter(value, "getPreviousReading");
        BigDecimal current = invokeDecimalGetter(value, "getCurrentReading");

        if (previous == null || current == null) {
            return true;
        }

        if (current.compareTo(previous) <= 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Current reading must be greater than previous reading")
                    .addPropertyNode("currentReading")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }

    private BigDecimal invokeDecimalGetter(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            return (BigDecimal) method.invoke(target);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }
}
