package com.spring.JavaT.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Validates flat vs tiered tariff fields on {@link com.spring.JavaT.tariff.dto.CreateTariffRequest}. */
@Documented
@Constraint(validatedBy = ValidTariffRequestValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTariffRequest {

    String message() default "Invalid tariff configuration";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
