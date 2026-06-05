package com.spring.JavaT.common.validation;

import com.spring.JavaT.common.TariffType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Method;
import java.math.BigDecimal;

public class ValidTariffRequestValidator implements ConstraintValidator<ValidTariffRequest, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        TariffType type = invokeEnum(value, "getTariffType", TariffType.class);
        if (type == null) {
            return true;
        }

        if (type == TariffType.FLAT) {
            BigDecimal rate = invokeDecimal(value, "getRatePerUnit");
            if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
                return fail(context, "ratePerUnit", "Flat tariff requires a positive ratePerUnit");
            }
            return true;
        }

        BigDecimal limit = invokeDecimal(value, "getTier1Limit");
        BigDecimal tier1 = invokeDecimal(value, "getTier1Rate");
        BigDecimal tier2 = invokeDecimal(value, "getTier2Rate");
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            return fail(context, "tier1Limit", "Tiered tariff requires a positive tier1Limit");
        }
        if (tier1 == null || tier1.compareTo(BigDecimal.ZERO) <= 0) {
            return fail(context, "tier1Rate", "Tiered tariff requires a positive tier1Rate");
        }
        if (tier2 == null || tier2.compareTo(BigDecimal.ZERO) <= 0) {
            return fail(context, "tier2Rate", "Tiered tariff requires a positive tier2Rate");
        }
        return true;
    }

    private boolean fail(ConstraintValidatorContext context, String field, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
        return false;
    }

    private BigDecimal invokeDecimal(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return (BigDecimal) m.invoke(target);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }

    private <E extends Enum<E>> E invokeEnum(Object target, String methodName, Class<E> type) {
        try {
            Method m = target.getClass().getMethod(methodName);
            Object result = m.invoke(target);
            return type.cast(result);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
