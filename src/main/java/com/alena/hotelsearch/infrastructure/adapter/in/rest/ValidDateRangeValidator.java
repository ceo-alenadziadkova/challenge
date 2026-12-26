package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ValidDateRangeValidator implements ConstraintValidator<ValidDateRange, SearchRequestDTO> {

    @Override
    public boolean isValid(SearchRequestDTO request, ConstraintValidatorContext context) {
        if (request == null || isBlank(request.checkIn()) || isBlank(request.checkOut())) {
            return true;
        }
        try {
            LocalDate checkIn = LocalDate.parse(request.checkIn(), RestApi.DATE_FORMAT);
            LocalDate checkOut = LocalDate.parse(request.checkOut(), RestApi.DATE_FORMAT);
            return checkIn.isBefore(checkOut);
        } catch (DateTimeParseException exception) {
            reject(context, RestApi.DATE_FORMAT_MESSAGE);
            return false;
        }
    }

    private static void reject(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
