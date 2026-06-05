package com.spring.JavaT.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Method;

/**
 * Validates paired {@code countryCode} and {@code phoneNumber} bean properties.
 */
public class ValidPhoneFieldsValidator implements ConstraintValidator<ValidPhoneFields, Object> {

    private boolean required;

    @Override
    public void initialize(ValidPhoneFields annotation) {
        this.required = annotation.required();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        String countryCode = invokeGetter(value, "getCountryCode");
        String phoneNumber = invokeGetter(value, "getPhoneNumber");

        if (!required && (phoneNumber == null || phoneNumber.isBlank())) {
            return true;
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            return fail(context, "phoneNumber", "Phone number is required");
        }

        String code = PhoneValidation.defaultCountryCode(countryCode);
        if (!PhoneValidation.isRwandaCountryCode(countryCode)) {
            return fail(context, "countryCode", ValidationMessages.COUNTRY_CODE_INVALID);
        }

        if (!PhoneValidation.isValidLocalNumber(code, phoneNumber)) {
            return fail(context, "phoneNumber", PhoneValidation.validationMessage(code));
        }

        return true;
    }

    private boolean fail(ConstraintValidatorContext context, String field, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
        return false;
    }

    private String invokeGetter(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            Object result = method.invoke(target);
            return result != null ? result.toString() : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
