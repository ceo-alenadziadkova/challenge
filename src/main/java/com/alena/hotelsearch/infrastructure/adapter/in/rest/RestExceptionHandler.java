package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

    public static final String TITLE_VALIDATION_FAILED = "Validation failed";
    public static final String TITLE_BAD_REQUEST = "Bad request";
    public static final String TITLE_NOT_FOUND = "Search not found";
    public static final String TITLE_PUBLISH_FAILED = "Search publication failed";
    public static final String DETAIL_INVALID_REQUEST = "invalid request";
    public static final String DETAIL_UNREADABLE_BODY = "Request body is missing or malformed";
    public static final String DETAIL_PUBLISH_FAILED = "The search could not be published. Retry later.";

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
        return problem(HttpStatus.BAD_REQUEST, TITLE_BAD_REQUEST, safeMessage(exception.getMessage()));
    }

    @ExceptionHandler(SearchNotFoundException.class)
    ProblemDetail handleNotFound(SearchNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, TITLE_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SearchPublishException.class)
    ProblemDetail handlePublishFailure(SearchPublishException exception) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, TITLE_PUBLISH_FAILED, DETAIL_PUBLISH_FAILED);
    }

    private ProblemDetail validationProblem(BindingResult bindingResult) {
        List<String> errors = new ArrayList<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.add(formatField(error.getField(), error.getDefaultMessage()));
        }
        for (ObjectError error : bindingResult.getGlobalErrors()) {
            errors.add(safeMessage(error.getDefaultMessage()));
        }
        return validationProblem(errors);
    }

    private ProblemDetail validationProblem(List<String> errors) {
        List<String> details = errors.isEmpty() ? List.of(DETAIL_INVALID_REQUEST) : sorted(errors);
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, TITLE_VALIDATION_FAILED, String.join("; ", details));
        problem.setProperty("errors", details);
        return problem;
    }

    private static List<String> sorted(List<String> errors) {
        List<String> details = new ArrayList<>(errors);
        details.sort(String::compareTo);
        return List.copyOf(details);
    }

    private static String formatField(String field, String message) {
        String text = safeMessage(message);
        if (field == null || field.isBlank()) {
            return text;
        }
        return field + ": " + text;
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }

    private static String safeMessage(String message) {
        return message == null || message.isBlank() ? DETAIL_INVALID_REQUEST : message;
    }
}
