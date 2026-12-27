package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import org.jspecify.annotations.NonNull;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    static final String TITLE_VALIDATION_FAILED = "Validation failed";
    static final String TITLE_BAD_REQUEST = "Bad request";
    static final String TITLE_NOT_FOUND = "Search not found";
    static final String TITLE_PUBLISH_FAILED = "Search publication failed";
    static final String TITLE_STORAGE_UNAVAILABLE = "Search storage unavailable";
    static final String DETAIL_UNREADABLE_BODY = "Request body is missing or malformed";
    static final String DETAIL_PUBLISH_FAILED = "The search could not be published. Retry later.";
    static final String DETAIL_STORAGE_UNAVAILABLE = "The search store is temporarily unavailable. Retry later.";

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        ProblemDetail problem = validationProblem(exception.getBindingResult());
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        List<String> errors = new ArrayList<>();
        exception.getParameterValidationResults().forEach(result -> {
            String field = result.getMethodParameter().getParameterName();
            result.getResolvableErrors().forEach(error -> errors.add(formatField(field, error.getDefaultMessage())));
        });
        ProblemDetail problem = validationProblem(errors);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, TITLE_BAD_REQUEST, DETAIL_UNREADABLE_BODY);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @ExceptionHandler(InvalidSearchException.class)
    ProblemDetail handleInvalidSearch(InvalidSearchException exception) {
        return problem(HttpStatus.BAD_REQUEST, TITLE_BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(SearchNotFoundException.class)
    ProblemDetail handleNotFound(SearchNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, TITLE_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SearchPublishException.class)
    ProblemDetail handlePublishFailure() {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, TITLE_PUBLISH_FAILED, DETAIL_PUBLISH_FAILED);
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ProblemDetail handleStorageFailure() {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, TITLE_STORAGE_UNAVAILABLE, DETAIL_STORAGE_UNAVAILABLE);
    }

    private ProblemDetail validationProblem(BindingResult bindingResult) {
        List<String> errors = new ArrayList<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.add(formatField(error.getField(), error.getDefaultMessage()));
        }
        for (ObjectError error : bindingResult.getGlobalErrors()) {
            errors.add(error.getDefaultMessage());
        }
        return validationProblem(errors);
    }

    private ProblemDetail validationProblem(List<String> errors) {
        List<String> details = errors.stream().sorted().toList();
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, TITLE_VALIDATION_FAILED, String.join("; ", details));
        problem.setProperty("errors", details);
        return problem;
    }

    private static String formatField(String field, String message) {
        return "%s: %s".formatted(field, message);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
