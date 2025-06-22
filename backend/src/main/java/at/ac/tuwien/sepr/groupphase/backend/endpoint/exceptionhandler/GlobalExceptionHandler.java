package at.ac.tuwien.sepr.groupphase.backend.endpoint.exceptionhandler;

import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.LockAcquireException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OwnerCannotLeaveException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.validation.ValidationException;
import net.minidev.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Register all your Java exceptions here to map them into meaningful HTTP exceptions.
 * If you have special cases which are only important for specific endpoints, use ResponseStatusExceptions
 * https://www.baeldung.com/exception-handling-for-rest-with-spring#responsestatusexception
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Value("${security.client.origin}")
    private String clientOrigin;

    private JSONObject createBodyForError(String error, String message) {
        LOGGER.trace("createBodyForError: error: {}, message: {}", error, message);

        JSONObject body = new JSONObject();
        body.put("title", error);
        body.put("message", message);
        return body;
    }

    private JSONObject createBodyForErrors(String error, String message, Map<String, String> details) {
        LOGGER.trace("createBodyForErrors: error: {}, details: {}", error, details);

        JSONObject body = new JSONObject();
        body.put("title", error);
        body.put("message", message);
        body.put("detail", details);
        return body;
    }

    @ExceptionHandler(value = {NotFoundException.class})
    protected ResponseEntity<Object> handleNotFound(RuntimeException ex, WebRequest request) {
        LOGGER.warn(ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Not found", ex.getMessage()), new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        LOGGER.warn("Invalid method argument: {}", ex.getMessage());

        Map<String, String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(FieldError::getField, field -> String.valueOf(field.getDefaultMessage())));

        Map<String, List<String>> globalErrorMap = new HashMap<>();

        for (ObjectError globalError : ex.getBindingResult().getGlobalErrors()) {
            String errorKey = globalError.getCodes() != null && globalError.getCodes().length > 0
                ? globalError.getCodes()[0]
                : "classValidation";

            globalErrorMap.computeIfAbsent(errorKey, k -> new ArrayList<>())
                .add(String.valueOf(globalError.getDefaultMessage()));
        }

        globalErrorMap.forEach((key, messages) -> {
            String combinedMessage = String.join("; ", messages);
            errors.put(key, combinedMessage);
        });

        return handleExceptionInternal(ex, createBodyForErrors("Invalid argument", "Invalid arguments passed to server", errors), headers,
            HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @ExceptionHandler(value = {ConflictException.class})
    protected ResponseEntity<Object> handleConflict(ConflictException ex, WebRequest request) {
        LOGGER.warn("Conflict: {}", ex.getConflicts());
        return handleExceptionInternal(ex, createBodyForErrors("Conflict error", "Conflicts occurred while processing request", ex.getConflicts()),
            new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(value = {BadCredentialsException.class})
    protected ResponseEntity<Object> handleAuthenticationException(BadCredentialsException ex, WebRequest request) {
        LOGGER.warn("Authentication failed: {}", ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Login failed", "Bad credentials"), new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(value = {AccessDeniedException.class})
    protected ResponseEntity<Object> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        LOGGER.warn("Access denied: {}", ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Forbidden access", "Access denied"), new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(value = {ConstraintViolationException.class})
    protected ResponseEntity<Object> handleConstraintViolationException(ConstraintViolationException ex, WebRequest request) {
        LOGGER.warn("Constraint violation: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();

        var map = ex.getConstraintViolations().stream()
            .collect(Collectors.toMap(
                constraintViolation -> {
                    // get argument name (last element in property path)
                    String result = "";
                    for (Path.Node node : constraintViolation.getPropertyPath()) {
                        result = node.getName();
                    }
                    return result != null ? result : "";
                },
                ConstraintViolation::getMessage
            ));

        return handleExceptionInternal(ex, createBodyForErrors("Validation failed", "Validation errors occurred while processing request", map), headers,
            HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
        HttpMessageNotReadableException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        LOGGER.warn("Invalid request body: {}", ex.getMessage());

        // Check for specific case: Enum parsing error
        if (ex.getCause() instanceof InvalidFormatException ife && ife.getTargetType().isEnum()) {
            String fieldName = ife.getPath().isEmpty()
                ? "field"
                : ife.getPath().getLast().getFieldName();

            String invalidValue = String.valueOf(ife.getValue());
            String validValues = Arrays.stream(ife.getTargetType().getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));

            Map<String, String> errors = Map.of(
                fieldName, String.format("Invalid value '%s'. Valid values are: %s", invalidValue, validValues)
            );

            return handleExceptionInternal(
                ex,
                createBodyForErrors("Invalid request body", "Invalid enum value provided", errors),
                headers,
                HttpStatus.BAD_REQUEST,
                request
            );
        }

        // Generic fallback for other parse errors
        return handleExceptionInternal(
            ex,
            createBodyForError("Invalid request body", "The request body contains invalid data"),
            headers,
            HttpStatus.BAD_REQUEST,
            request
        );
    }

    @ExceptionHandler(value = {ValidationException.class})
    protected ResponseEntity<Object> handleValidationException(ValidationException ex, WebRequest request) {
        // if this doesn't give you the format you want, write a separate handler for the child class you're handling
        LOGGER.warn("Validation failed: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        return handleExceptionInternal(ex, createBodyForError("Validation failed", ex.getMessage()), headers, HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex, HttpHeaders headers, HttpStatusCode status,
                                                                          WebRequest request) {
        LOGGER.warn("File upload exceeded max size: {}", ex.getMessage());
        HttpHeaders newHeaders = new HttpHeaders(headers);
        newHeaders.set("Access-Control-Allow-Origin", clientOrigin);
        return super.handleMaxUploadSizeExceededException(ex, newHeaders, status, request);
    }

    @ExceptionHandler(value = {Exception.class})
    protected ResponseEntity<Object> handleGenericException(Exception ex, WebRequest request) {
        LOGGER.error("An unexpected error occurred: {} {}", ex, ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Internal Server Error", "An unexpected error occurred on the server."), new HttpHeaders(),
            HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(value = {InvalidInviteTokenException.class})
    protected ResponseEntity<Object> handleInvalidInviteTokenException(InvalidInviteTokenException ex, WebRequest request) {
        LOGGER.warn("Processing of invite token failed: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        return handleExceptionInternal(ex, createBodyForError("Processing of invite token failed", ex.getMessage()), headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(value = {OwnerCannotLeaveException.class})
    protected ResponseEntity<Object> handleOwnerCannotLeaveException(OwnerCannotLeaveException ex, WebRequest request) {
        LOGGER.warn("Owner is not allowed to leave his/her trips: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        return handleExceptionInternal(ex, createBodyForError("Owner is not allowed to leave his/her trips", ex.getMessage()), headers, HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(value = {LockAcquireException.class})
    protected ResponseEntity<Object> handleLockAcquireException(LockAcquireException ex, WebRequest request) {
        LOGGER.info("User tried acquiring lock and failed: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        return handleExceptionInternal(ex, createBodyForError("Could not acquire lock:", ex.getMessage()), headers, HttpStatus.CONFLICT, request);
    }
}
