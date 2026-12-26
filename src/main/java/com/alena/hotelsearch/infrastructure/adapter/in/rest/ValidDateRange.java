package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.domain.model.HotelSearch;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ValidDateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateRange {

    String message() default HotelSearch.CHECK_IN_BEFORE_CHECK_OUT;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
